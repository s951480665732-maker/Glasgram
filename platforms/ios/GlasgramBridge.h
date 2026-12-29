#ifndef GLASGRAM_BRIDGE_H
#define GLASGRAM_BRIDGE_H

#ifdef __cplusplus
extern "C" {
#endif

char *glasgram_version(void);
char *glasgram_icons_json(void);
char *glasgram_transform_text(const char *mode, const char *input);
void glasgram_free_string(char *ptr);

#ifdef __cplusplus
}
#endif

#endif /* GLASGRAM_BRIDGE_H */
