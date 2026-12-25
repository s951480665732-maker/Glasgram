/*
 * Glasgram — Custom Telegram Client based on exteraGram (https://github.com/exteraSquad/exteraGram)
 * Licensed under GNU GPL v3.0 or later, with ADDITIONAL_TERMS.md.
 */

package app.glasgram.icons

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ConnectionsManager
import org.telegram.messenger.FileLoader
import org.telegram.messenger.FileLog
import org.telegram.messenger.MessagesController
import org.telegram.messenger.MessagesStorage
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.UserConfig
import org.telegram.messenger.Utilities
import org.telegram.tgnet.TLRPC
import java.io.File
import java.io.FileOutputStream
import java.util.ArrayList

/**
 * Renders any Glasgram icon pack entry onto a 640x640 JPEG with a matching style backdrop
 * and uploads it as the user's actual Telegram profile avatar via TL_photos_uploadProfilePhoto.
 */
object GlasgramProfileAvatar {

    private const val AVATAR_SIZE_PX = 640
    private const val JPEG_QUALITY = 94

    @Volatile
    private var activeDelegate: NotificationCenter.NotificationCenterDelegate? = null

    @Volatile
    private var activePath: String? = null

    fun applyIconAsProfilePhoto(
        context: Context,
        account: Int,
        icon: GlasgramIconCatalog.IconEntry,
        onComplete: (ok: Boolean, message: String) -> Unit,
    ) {
        val appContext = context.applicationContext
        Utilities.globalQueue.postRunnable {
            try {
                val file = renderIconToJpeg(appContext, icon)
                if (file == null || !file.exists()) {
                    AndroidUtilities.runOnUIThread {
                        onComplete(false, "Не удалось подготовить файл аватара")
                    }
                    return@postRunnable
                }
                val uploadPath = file.absolutePath
                AndroidUtilities.runOnUIThread {
                    startUpload(account, uploadPath, icon, onComplete)
                }
            } catch (t: Throwable) {
                FileLog.e("Glasgram failed to render profile avatar", t)
                AndroidUtilities.runOnUIThread {
                    onComplete(false, "Ошибка подготовки аватара")
                }
            }
        }
    }

    private fun renderIconToJpeg(
        context: Context,
        icon: GlasgramIconCatalog.IconEntry,
    ): File? {
        val resId = GlasgramIconCatalog.resolveDrawableResId(context, icon)
        if (resId == 0) return null

        val drawable = context.resources.getDrawable(resId, context.theme) ?: return null
        val bitmap = Bitmap.createBitmap(AVATAR_SIZE_PX, AVATAR_SIZE_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Fill rounded icon corners with a matching style gradient so JPEG never has black edges
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, AVATAR_SIZE_PX.toFloat(),
                icon.style.surfaceTopColor,
                icon.style.surfaceBottomColor,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, AVATAR_SIZE_PX.toFloat(), AVATAR_SIZE_PX.toFloat(), bgPaint)

        val pad = (AVATAR_SIZE_PX * 0.08f).toInt()
        drawable.setBounds(pad, pad, AVATAR_SIZE_PX - pad, AVATAR_SIZE_PX - pad)
        drawable.draw(canvas)

        val cacheDir = FileLoader.getDirectory(FileLoader.MEDIA_DIR_CACHE)
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        val outFile = File(cacheDir, "glasgram_avatar_${icon.id}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
        }
        bitmap.recycle()
        return outFile
    }

    private fun startUpload(
        account: Int,
        uploadPath: String,
        icon: GlasgramIconCatalog.IconEntry,
        onComplete: (ok: Boolean, message: String) -> Unit,
    ) {
        val nc = NotificationCenter.getInstance(account)
        clearPendingDelegate(nc)

        val delegate = NotificationCenter.NotificationCenterDelegate { id, _, args ->
            if (args == null || args.isEmpty()) return@NotificationCenterDelegate
            val location = args[0] as? String ?: return@NotificationCenterDelegate
            if (location != activePath) return@NotificationCenterDelegate

            if (id == NotificationCenter.fileUploadFailed) {
                clearPendingDelegate(nc)
                onComplete(false, "Не удалось загрузить аватар в Telegram")
                return@NotificationCenterDelegate
            }

            if (id == NotificationCenter.fileUploaded && args.size >= 2) {
                val inputFile = args[1] as? TLRPC.InputFile
                clearPendingDelegate(nc)
                if (inputFile == null) {
                    onComplete(false, "Пустой ответ загрузки файла")
                    return@NotificationCenterDelegate
                }
                sendUploadProfilePhotoRequest(account, inputFile, icon, onComplete)
            }
        }

        activePath = uploadPath
        activeDelegate = delegate
        nc.addObserver(delegate, NotificationCenter.fileUploaded)
        nc.addObserver(delegate, NotificationCenter.fileUploadFailed)
        FileLoader.getInstance(account).uploadFile(uploadPath, false, true, ConnectionsManager.FileTypePhoto)
    }

    private fun sendUploadProfilePhotoRequest(
        account: Int,
        inputFile: TLRPC.InputFile,
        icon: GlasgramIconCatalog.IconEntry,
        onComplete: (ok: Boolean, message: String) -> Unit,
    ) {
        val req = TLRPC.TL_photos_uploadProfilePhoto()
        req.file = inputFile
        req.flags = req.flags or 1

        ConnectionsManager.getInstance(account).sendRequest(req) { response, error ->
            if (error != null || response !is TLRPC.TL_photos_photo) {
                AndroidUtilities.runOnUIThread {
                    val errText = error?.text ?: "неизвестная ошибка"
                    onComplete(false, "Не удалось обновить фото профиля: $errText")
                }
                return@sendRequest
            }

            val mc = MessagesController.getInstance(account)
            val uc = UserConfig.getInstance(account)
            var user = mc.getUser(uc.clientUserId)
            if (user == null) {
                user = uc.currentUser
                if (user != null) {
                    mc.putUser(user, true)
                }
            } else {
                uc.currentUser = user
            }

            if (user != null) {
                val sizes = response.photo.sizes
                val smallSize = FileLoader.getClosestPhotoSizeWithSize(sizes, 100)
                val bigSize = FileLoader.getClosestPhotoSizeWithSize(sizes, 1000)
                user.photo = TLRPC.TL_userProfilePhoto().apply {
                    photo_id = response.photo.id
                    if (smallSize != null) {
                        photo_small = smallSize.location
                    }
                    if (bigSize != null) {
                        photo_big = bigSize.location
                    }
                }
                val users = ArrayList<TLRPC.User>(1)
                users.add(user)
                MessagesStorage.getInstance(account).putUsersAndChats(users, null, false, true)
            }

            AndroidUtilities.runOnUIThread {
                val nc = NotificationCenter.getInstance(account)
                nc.postNotificationName(NotificationCenter.mainUserInfoChanged)
                nc.postNotificationName(NotificationCenter.updateInterfaces, MessagesController.UPDATE_MASK_AVATAR)
                uc.saveConfig(true)
                onComplete(true, "Аватар профиля обновлён: «${icon.title}»")
            }
        }
    }

    private fun clearPendingDelegate(nc: NotificationCenter) {
        val prev = activeDelegate
        if (prev != null) {
            nc.removeObserver(prev, NotificationCenter.fileUploaded)
            nc.removeObserver(prev, NotificationCenter.fileUploadFailed)
            activeDelegate = null
        }
        activePath = null
    }
}
