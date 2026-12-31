LOCAL_PATH := $(call my-dir)
include $(CLEAR_VARS)
LOCAL_MODULE := lunar
LOCAL_SRC_FILES := lunar.cpp stacking_jni.cpp wavelet_jni.cpp restoration_jni.cpp
LOCAL_CPPFLAGS := -std=c++17
LOCAL_CPP_FEATURES := exceptions
LOCAL_LDFLAGS := -Wl,-z,max-page-size=16384
include $(BUILD_SHARED_LIBRARY)
