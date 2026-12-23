#include <sys/system_properties.h>
#include <cstring>
#include <map>
#include <mutex>
#include <string>
#include "./xdl.h"
#include <android/log.h>
#include <dlfcn.h>
#include "Dobby/dobby.h"
#include "VirtualSpoof.h"


#define LOG_TAG "VirtualSpoof"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)

// Spoof table for this process, filled from the space's device profile via
// NativeCore.setSpoofedProperties. Empty until then (host/server processes
// never fill it, so they keep seeing the real device).
static std::map<std::string, std::string> spoofed_props;
static std::mutex spoofed_props_mutex;

void virtual_spoof_set_properties(JNIEnv *env, jobjectArray keys, jobjectArray values) {
    if (keys == nullptr || values == nullptr) {
        return;
    }
    jsize count = env->GetArrayLength(keys);
    if (env->GetArrayLength(values) < count) {
        count = env->GetArrayLength(values);
    }
    std::map<std::string, std::string> next;
    for (jsize i = 0; i < count; i++) {
        auto key = (jstring) env->GetObjectArrayElement(keys, i);
        auto value = (jstring) env->GetObjectArrayElement(values, i);
        if (key != nullptr && value != nullptr) {
            const char *key_chars = env->GetStringUTFChars(key, nullptr);
            const char *value_chars = env->GetStringUTFChars(value, nullptr);
            if (key_chars != nullptr && value_chars != nullptr) {
                next[key_chars] = value_chars;
            }
            if (key_chars != nullptr) {
                env->ReleaseStringUTFChars(key, key_chars);
            }
            if (value_chars != nullptr) {
                env->ReleaseStringUTFChars(value, value_chars);
            }
        }
        if (key != nullptr) {
            env->DeleteLocalRef(key);
        }
        if (value != nullptr) {
            env->DeleteLocalRef(value);
        }
    }
    {
        std::lock_guard<std::mutex> lock(spoofed_props_mutex);
        spoofed_props = std::move(next);
    }
    LOGD("VirtualSpoof: %d spoofed properties installed", (int) count);
}

static int (*orig_system_property_get)(const char *name, char *value) = nullptr;


int my_system_property_get(const char *name, char *value) {
    {
        std::lock_guard<std::mutex> lock(spoofed_props_mutex);
        auto it = spoofed_props.find(name);
        if (it != spoofed_props.end()) {
            strncpy(value, it->second.c_str(), PROP_VALUE_MAX - 1);
            value[PROP_VALUE_MAX - 1] = '\0';
            return (int) strlen(value);
        }
    }
    if (orig_system_property_get) {
        return orig_system_property_get(name, value);
    }
    value[0] = '\0';
    return 0;
}

void install_property_get_hook() {
    void* handle = xdl_open("libc.so", XDL_DEFAULT);
    void* target = xdl_dsym(handle, "__system_property_get", nullptr);
    if (target) {
        if (DobbyHook(target, (void*)my_system_property_get, (void**)&orig_system_property_get) == 0) {
            LOGD("Spoof installed successfully");
        } else {
            LOGD("Spoof hook failed");
        }
        xdl_close(handle);
    } else{
        xdl_close(handle);
    }

}


__attribute__((constructor)) void init_virtual_spoof()
{
    install_property_get_hook();
    LOGD("VirtualSpoof: __system_property_get hook loaded");
}
