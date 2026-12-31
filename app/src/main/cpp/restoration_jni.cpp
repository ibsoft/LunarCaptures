#include <jni.h>
#include "restoration.hpp"
extern "C" JNIEXPORT jfloatArray JNICALL Java_io_lunarcaptures_NativeRestoration_render(JNIEnv* env,jobject,jfloatArray input,jint w,jint h,jdouble sigma,jint iterations,jobject flag) {
 try {
  if(!input || !flag || w<3 || h<3 || w>3840 || h>2160 || env->GetArrayLength(input)!=int64_t(w)*h) throw std::invalid_argument("restoration_input");
  const auto method=env->GetMethodID(env->GetObjectClass(flag),"get","()Z");if(!method) return nullptr;
  auto cancelled=[&] { return env->CallBooleanMethod(flag,method)==JNI_TRUE; };
  if(cancelled()) throw lunar::Cancelled();
  std::vector<float> pixels(size_t(w)*h);env->GetFloatArrayRegion(input,0,pixels.size(),pixels.data());if(env->ExceptionCheck()) return nullptr;
  const auto output=lunar::richardsonLucy(pixels,w,h,sigma,iterations,cancelled);
  auto result=env->NewFloatArray(output.size());if(result) env->SetFloatArrayRegion(result,0,output.size(),output.data());return result;
 } catch(const lunar::Cancelled&) { env->ThrowNew(env->FindClass("java/util/concurrent/CancellationException"),"restoration_cancelled"); }
 catch(const std::bad_alloc&) { env->ThrowNew(env->FindClass("java/lang/OutOfMemoryError"),"restoration_memory"); }
 catch(const std::exception& e) { env->ThrowNew(env->FindClass("java/lang/IllegalArgumentException"),e.what()); }
 return nullptr;
}
