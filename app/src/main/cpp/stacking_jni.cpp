#include <jni.h>
#include "stacking.hpp"
#include <memory>
#include <mutex>
#include <unordered_map>
namespace {
struct OwnedStack { std::mutex mutex;lunar::Stack stack;OwnedStack(std::vector<uint8_t> p,int w,int h,int r):stack(std::move(p),w,h,r){} };
std::mutex registryMutex;std::unordered_map<jlong,std::shared_ptr<OwnedStack>> registry;jlong nextHandle=1;
std::shared_ptr<OwnedStack> get(jlong handle) {
 std::lock_guard<std::mutex> guard(registryMutex);auto item=registry.find(handle);
 if(item==registry.end()) throw std::invalid_argument("closed_stack");return item->second;
}
std::vector<uint8_t> bytes(JNIEnv* env,jbyteArray input,size_t size) {
 if(!input || size>3840u*2160u || env->GetArrayLength(input)!=jlong(size)) throw std::invalid_argument("frame_size");
 std::vector<uint8_t> p(size);env->GetByteArrayRegion(input,0,size,reinterpret_cast<jbyte*>(p.data()));
 if(env->ExceptionCheck()) throw std::runtime_error("array_read");return p;
}
void exception(JNIEnv* env,const std::exception& e) {
 if(!env->ExceptionCheck()) env->ThrowNew(env->FindClass("java/lang/IllegalArgumentException"),e.what());
}
void memoryError(JNIEnv* env) { if(!env->ExceptionCheck()) env->ThrowNew(env->FindClass("java/lang/OutOfMemoryError"),"stack_memory"); }
}
extern "C" JNIEXPORT jlong JNICALL Java_io_lunarcaptures_NativeStack_create(JNIEnv* env,jobject,jbyteArray reference,jint w,jint h,jint radius) {
 try {
  if(w<32 || h<32 || w>3840 || h>2160) throw std::invalid_argument("stack_dimensions");
  auto value=std::make_shared<OwnedStack>(bytes(env,reference,size_t(w)*h),w,h,radius);
  std::lock_guard<std::mutex> guard(registryMutex);const jlong handle=nextHandle++;registry.emplace(handle,std::move(value));return handle;
 } catch(const std::bad_alloc&) { memoryError(env); } catch(const std::exception& e) { exception(env,e); }return 0;
}
extern "C" JNIEXPORT jdoubleArray JNICALL Java_io_lunarcaptures_NativeStack_add(JNIEnv* env,jobject,jlong handle,jbyteArray frame) {
 try {
  auto value=get(handle);std::lock_guard<std::mutex> guard(value->mutex);
  const auto a=value->stack.add(bytes(env,frame,value->stack.size()));
  const jdouble data[]={a.dx,a.dy,a.correlation,double(a.reason)};
  auto result=env->NewDoubleArray(4);if(result) env->SetDoubleArrayRegion(result,0,4,data);return result;
 } catch(const std::bad_alloc&) { memoryError(env); } catch(const std::exception& e) { exception(env,e); }return nullptr;
}
extern "C" JNIEXPORT jintArray JNICALL Java_io_lunarcaptures_NativeStack_info(JNIEnv* env,jobject,jlong handle) {
 try {
  auto value=get(handle);std::lock_guard<std::mutex> guard(value->mutex);const auto data=value->stack.info();
  auto result=env->NewIntArray(6);if(result) env->SetIntArrayRegion(result,0,6,data.data());return result;
 } catch(const std::exception& e) { exception(env,e); }return nullptr;
}
extern "C" JNIEXPORT jfloatArray JNICALL Java_io_lunarcaptures_NativeStack_master(JNIEnv* env,jobject,jlong handle) {
 try {
  auto value=get(handle);std::lock_guard<std::mutex> guard(value->mutex);const auto data=value->stack.master();
  auto result=env->NewFloatArray(data.size());if(result) env->SetFloatArrayRegion(result,0,data.size(),data.data());return result;
 } catch(const std::bad_alloc&) { memoryError(env); } catch(const std::exception& e) { exception(env,e); }return nullptr;
}
extern "C" JNIEXPORT void JNICALL Java_io_lunarcaptures_NativeStack_close(JNIEnv*,jobject,jlong handle) {
 std::lock_guard<std::mutex> guard(registryMutex);registry.erase(handle);
}
