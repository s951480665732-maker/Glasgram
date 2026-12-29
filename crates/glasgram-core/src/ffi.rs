//! C ABI bindings so iPhone (SwiftUI) and Android (Kotlin/JNI) can call `glasgram-core` directly.

use std::ffi::{CStr, CString};
use std::os::raw::c_char;

use crate::{icons, text_tools, VERSION};

#[no_mangle]
pub extern "C" fn glasgram_version() -> *mut c_char {
    CString::new(VERSION).unwrap_or_default().into_raw()
}

#[no_mangle]
pub extern "C" fn glasgram_icons_json() -> *mut c_char {
    CString::new(icons::icons_to_json()).unwrap_or_default().into_raw()
}

/// # Safety
/// `mode` and `input` must be valid null-terminated UTF-8 C strings.
#[no_mangle]
pub unsafe extern "C" fn glasgram_transform_text(
    mode: *const c_char,
    input: *const c_char,
) -> *mut c_char {
    if mode.is_null() || input.is_null() {
        return std::ptr::null_mut();
    }
    let m = CStr::from_ptr(mode).to_string_lossy();
    let s = CStr::from_ptr(input).to_string_lossy();
    let out = match m.as_ref() {
        "aero" => text_tools::to_aero(&s),
        "mock" => text_tools::to_mock(&s),
        "small" => text_tools::to_small_caps(&s),
        "vapor" => text_tools::to_vapor(&s),
        "flip" => text_tools::to_upside_down(&s),
        _ => s.into_owned(),
    };
    CString::new(out).unwrap_or_default().into_raw()
}

/// # Safety
/// `ptr` must have been returned by one of the `glasgram_*` functions in this module.
#[no_mangle]
pub unsafe extern "C" fn glasgram_free_string(ptr: *mut c_char) {
    if !ptr.is_null() {
        let _ = CString::from_raw(ptr);
    }
}
