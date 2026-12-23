



#include "IO.h"
#include "Log.h"

jmethodID getAbsolutePathMethodId;

list<IO::RelocateInfo> relocate_rule;

char *replace(const char *str, const char *src, const char *dst) {
    const char *pos = str;
    int count = 0;
    while ((pos = strstr(pos, src))) {
        count++;
        pos += strlen(src);
    }

    size_t result_len = strlen(str) + (strlen(dst) - strlen(src)) * count + 1;
    char *result = (char *) malloc(result_len);
    // Was memset(result, 0, strlen(result)) on uninitialized heap:
    // strlen reads garbage and can overflow the allocation (heap
    // corruption -> SIGABRT). Zero the full buffer instead.
    memset(result, 0, result_len);

    const char *left = str;
    const char *right = nullptr;

    while ((right = strstr(left, src))) {
        strncat(result, left, right - left);
        strcat(result, dst);
        right += strlen(src);
        left = right;
    }
    strcat(result, left);
    return result;
}

const char *IO::redirectPath(const char *__path) {
    
    if (strstr(__path, "resource-cache")) {
        ALOGD("Blocking resource-cache path: %s", __path);
        return "/dev/null";
    }
    
    
    if (strstr(__path, "@idmap")) {
        ALOGD("Blocking idmap path: %s", __path);
        return "/dev/null";
    }
    
    
    if (strstr(__path, "systemui") && (strstr(__path, ".frro") || strstr(__path, "-accent-") || strstr(__path, "-dynamic-") || strstr(__path, "-neutral-"))) {
        ALOGD("Blocking systemui problematic path: %s", __path);
        return "/dev/null";
    }
    
    
    if (strstr(__path, "data@resource-cache@")) {
        ALOGD("Blocking data@resource-cache@ pattern: %s", __path);
        return "/dev/null";
    }
    
    
    if (strstr(__path, ".frro")) {
        ALOGD("Blocking .frro file: %s", __path);
        return "/dev/null";
    }
    
    
    if (strstr(__path, "systemui")) {
        ALOGD("Blocking systemui path: %s", __path);
        return "/dev/null";
    }

    // Longest boundary prefix match. The old strstr first-hit let the
    // gms rule swallow gms.all_optional_modules (and gsf swallow
    // gsf.login) into spliced nonexistent directories during GMS init.
    if (strstr(__path, "/clonespace/")) {
        return __path;
    }
    IO::RelocateInfo *best = nullptr;
    size_t bestLen = 0;
    size_t pathLen = strlen(__path);
    for (auto &info : relocate_rule) {
        size_t targetLen = strlen(info.targetPath);
        if (targetLen <= bestLen || targetLen > pathLen) continue;
        if (strncmp(__path, info.targetPath, targetLen) != 0) continue;
        if (targetLen < pathLen && __path[targetLen] != '/') continue;
        best = &info;
        bestLen = targetLen;
    }
    if (best != nullptr) {
        size_t resultLen = pathLen - bestLen + strlen(best->relocatePath) + 1;
        char *ret = (char *) malloc(resultLen);
        memset(ret, 0, resultLen);
        strcat(ret, best->relocatePath);
        strcat(ret, __path + bestLen);
        return ret;
    }
    return __path;
}

jstring IO::redirectPath(JNIEnv *env, jstring path) {




    return EngineCore::redirectPathString(env, path);
}

jobject IO::redirectPath(JNIEnv *env, jobject path) {






    return EngineCore::redirectPathFile(env, path);
}

void IO::addRule(const char *targetPath, const char *relocatePath) {
    IO::RelocateInfo info{};
    info.targetPath = targetPath;
    info.relocatePath = relocatePath;
    relocate_rule.push_back(info);
}

void IO::init(JNIEnv *env) {
    jclass tmpFile = env->FindClass("java/io/File");
    getAbsolutePathMethodId = env->GetMethodID(tmpFile, "getAbsolutePath", "()Ljava/lang/String;");
}
