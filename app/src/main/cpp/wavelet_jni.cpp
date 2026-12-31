#include <jni.h>
#include "wavelet.hpp"
extern "C" JNIEXPORT jfloatArray JNICALL Java_io_lunarcaptures_NativeWavelet_render(JNIEnv* env,jobject,jfloatArray input,jint w,jint h,jfloatArray gains,jfloatArray thresholds,jobject flag) {
 try {
  if(!input || !gains || !thresholds || !flag || w<3 || h<3 || w>3840 || h>2160 || env->GetArrayLength(input)!=int64_t(w)*h || env->GetArrayLength(gains)!=6 || env->GetArrayLength(thresholds)!=6) throw std::invalid_argument("wavelet_input");
  const auto method=env->GetMethodID(env->GetObjectClass(flag),"get","()Z");if(!method) return nullptr;
  auto cancelled=[&] { return env->CallBooleanMethod(flag,method)==JNI_TRUE; };
  if(cancelled()) throw lunar::Cancelled();
  std::array<float,6> g{},t{};env->GetFloatArrayRegion(gains,0,6,g.data());env->GetFloatArrayRegion(thresholds,0,6,t.data());
  std::vector<float> pixels(size_t(w)*h);env->GetFloatArrayRegion(input,0,pixels.size(),pixels.data());if(env->ExceptionCheck()) return nullptr;
  const auto output=lunar::wavelet(std::move(pixels),w,h,g,t,cancelled);
  auto result=env->NewFloatArray(output.size());if(result) env->SetFloatArrayRegion(result,0,output.size(),output.data());return result;
 } catch(const lunar::Cancelled&) { env->ThrowNew(env->FindClass("java/util/concurrent/CancellationException"),"wavelet_cancelled"); }
 catch(const std::bad_alloc&) { env->ThrowNew(env->FindClass("java/lang/OutOfMemoryError"),"wavelet_memory"); }
 catch(const std::exception& e) { env->ThrowNew(env->FindClass("java/lang/IllegalArgumentException"),e.what()); }
 return nullptr;
}
