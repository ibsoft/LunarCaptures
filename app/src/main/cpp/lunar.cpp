#include <jni.h>
extern "C" JNIEXPORT jlong JNICALL Java_io_lunarcaptures_Studio_bufferCount(JNIEnv*, jobject, jlong bytes, jint width, jint height) {
    // Count complete RGB float buffers that fit in a supplied budget.
    return bytes > 0 && width > 0 && height > 0 ? bytes / width / height / (3 * sizeof(float)) : 0;
}

#include "quality.hpp"
#include <vector>
extern "C" JNIEXPORT jdoubleArray JNICALL Java_io_lunarcaptures_NativeQuality_measure(JNIEnv* env,jobject,jbyteArray input,jint w,jint h,jint white) {
 if(!input || w<3 || h<3 || w>3840 || h>2160 || env->GetArrayLength(input)!=int64_t(w)*h || white<1 || white>255) {
  env->ThrowNew(env->FindClass("java/lang/IllegalArgumentException"),"invalid_luminance");return nullptr;
 }
 try {
  std::vector<uint8_t> pixels(size_t(w)*h);
  env->GetByteArrayRegion(input,0,pixels.size(),reinterpret_cast<jbyte*>(pixels.data()));
  if(env->ExceptionCheck()) return nullptr;
  const auto q=lunar::quality(pixels.data(),pixels.size(),w,h,white);
  auto result=env->NewDoubleArray(q.size());
  if(result) env->SetDoubleArrayRegion(result,0,q.size(),q.data());
  return result;
 } catch(const std::bad_alloc&) {
  env->ThrowNew(env->FindClass("java/lang/OutOfMemoryError"),"quality_buffer");return nullptr;
 }
}
