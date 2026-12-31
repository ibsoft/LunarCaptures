#pragma once
#include <vector>
#include <array>
#include <algorithm>
#include <cmath>
#include <cstdint>
#include <stdexcept>
namespace lunar {
struct Alignment { double dx=0,dy=0,correlation=-1;int reason=1;bool accepted() const { return reason==0; } };
template<class T> double ncc(const std::vector<T>& a,const std::vector<T>& b,int w,int h,int dx,int dy,int margin,int step=1) {
 double sa=0,sb=0,saa=0,sbb=0,sab=0,n=0;
 for(int y=margin;y<h-margin;y+=step) for(int x=margin;x<w-margin;x+=step) {
  const double av=a[size_t(y)*w+x],bv=b[size_t(y+dy)*w+x+dx];
  sa+=av;sb+=bv;saa+=av*av;sbb+=bv*bv;sab+=av*bv;n++;
 }
 if(n<16) return -2;
 const double va=saa-sa*sa/n,vb=sbb-sb*sb/n;
 if(va<=1e-8 || vb<=1e-8) return -2;
 return std::clamp((sab-sa*sb/n)/std::sqrt(va*vb),-1.0,1.0);
}
inline std::vector<float> reduce(const std::vector<uint8_t>& p,int w,int h,int scale) {
 const int dw=w/scale,dh=h/scale;std::vector<float> out(size_t(dw)*dh);
 for(int y=0;y<dh;y++) for(int x=0;x<dw;x++) {
  double sum=0;for(int j=0;j<scale;j++) for(int i=0;i<scale;i++) sum+=p[size_t(y*scale+j)*w+x*scale+i];
  out[size_t(y)*dw+x]=sum/(scale*scale);
 }
 return out;
}
inline Alignment align(const std::vector<uint8_t>& ref,const std::vector<uint8_t>& frame,int w,int h,int radius) {
 if(w<32 || h<32 || w>3840 || h>2160 || ref.size()!=size_t(w)*h || frame.size()!=ref.size() || radius<1 || radius>64 || radius>(std::min(w,h)-8)/4) throw std::invalid_argument("alignment_bounds");
 const int scale=std::max(1,(std::max(w,h)+127)/128),cw=w/scale,ch=h/scale;
 const int cr=std::max(1,(radius+scale-1)/scale);
 const auto a=reduce(ref,w,h,scale),b=reduce(frame,w,h,scale);
 double peak=-2;int bx=0,by=0;std::vector<std::array<double,3>> coarse;
 for(int y=-cr;y<=cr;y++) for(int x=-cr;x<=cr;x++) {
  const double score=ncc(a,b,cw,ch,x,y,cr+1);coarse.push_back({double(x),double(y),score});
  if(score>peak) { peak=score;bx=x;by=y; }
 }
 if(peak<=-1) return {};
 double second=-2;for(const auto& item:coarse) if(std::abs(item[0]-bx)>1 || std::abs(item[1]-by)>1) second=std::max(second,item[2]);
 if(peak-second<.001) return {double(bx*scale),double(by*scale),peak,4};
 const int seedX=bx*scale,seedY=by*scale,step=std::max(1,(std::max(w,h)+127)/128);
 peak=-2;
 for(int y=std::max(-radius,seedY-scale-1);y<=std::min(radius,seedY+scale+1);y++)
  for(int x=std::max(-radius,seedX-scale-1);x<=std::min(radius,seedX+scale+1);x++) {
   const double score=ncc(ref,frame,w,h,x,y,radius+1,step);
   if(score>peak) { peak=score;bx=x;by=y; }
  }
 if(peak<.6) return {double(bx),double(by),peak,2};
 if(std::abs(bx)==radius || std::abs(by)==radius) return {double(bx),double(by),peak,3};
 if(peak>=1-1e-12) return {double(bx),double(by),peak,0};
 auto sub=[&](double left,double right) {
  const double denominator=left-2*peak+right;
  if(denominator>=-1e-12) return 0.0;
  return std::clamp(.5*(left-right)/denominator,-.5,.5);
 };
 double dx=bx+sub(ncc(ref,frame,w,h,bx-1,by,radius+1,step),ncc(ref,frame,w,h,bx+1,by,radius+1,step));
 double dy=by+sub(ncc(ref,frame,w,h,bx,by-1,radius+1,step),ncc(ref,frame,w,h,bx,by+1,radius+1,step));
 if(std::abs(dx)<1e-4) dx=0;
 if(std::abs(dy)<1e-4) dy=0;
 return {dx,dy,peak,0};
}
class Stack {
 int w_,h_,radius_;std::vector<uint8_t> reference_;std::vector<double> sum_;std::vector<uint32_t> count_;
 int left_=0,top_=0,right_,bottom_,used_=1,rejected_=0;
public:
 Stack(std::vector<uint8_t> reference,int w,int h,int radius):w_(w),h_(h),radius_(radius),reference_(std::move(reference)),right_(w),bottom_(h) {
  if(w<32 || h<32 || w>3840 || h>2160 || reference_.size()!=size_t(w)*h || radius<1 || radius>64 || radius>(std::min(w,h)-8)/4) throw std::invalid_argument("stack_bounds");
  sum_.assign(reference_.begin(),reference_.end());count_.assign(reference_.size(),1);
 }
 size_t size() const { return reference_.size(); }
 Alignment add(const std::vector<uint8_t>& frame) {
  if(used_+rejected_>=20000) throw std::invalid_argument("stack_frame_limit");
  auto result=align(reference_,frame,w_,h_,radius_);
  if(result.accepted()) accumulate(frame,result.dx,result.dy);else rejected_++;
  return result;
 }
 void accumulate(const std::vector<uint8_t>& frame,double dx,double dy) {
  if(frame.size()!=reference_.size() || !std::isfinite(dx) || !std::isfinite(dy) || std::abs(dx)>radius_ || std::abs(dy)>radius_ || used_>=20000) throw std::invalid_argument("stack_shift");
  const int left=std::max(0,int(std::ceil(-dx))),top=std::max(0,int(std::ceil(-dy)));
  const int right=std::min(w_,int(std::floor(w_-1-dx))+1),bottom=std::min(h_,int(std::floor(h_-1-dy))+1);
  for(int y=top;y<bottom;y++) for(int x=left;x<right;x++) {
   const double sx=x+dx,sy=y+dy;const int x0=int(std::floor(sx)),y0=int(std::floor(sy)),x1=std::min(w_-1,x0+1),y1=std::min(h_-1,y0+1);
   const double fx=sx-x0,fy=sy-y0;
   const double value=(1-fy)*((1-fx)*frame[size_t(y0)*w_+x0]+fx*frame[size_t(y0)*w_+x1])+fy*((1-fx)*frame[size_t(y1)*w_+x0]+fx*frame[size_t(y1)*w_+x1]);
   sum_[size_t(y)*w_+x]+=value;count_[size_t(y)*w_+x]++;
  }
  used_++;left_=std::max(left_,left);top_=std::max(top_,top);right_=std::min(right_,right);bottom_=std::min(bottom_,bottom);
 }
 std::array<int,6> info() const { return {left_,top_,right_-left_,bottom_-top_,used_,rejected_}; }
 std::vector<float> master() const {
  if(used_<2 || right_<=left_ || bottom_<=top_) throw std::invalid_argument("insufficient_aligned_frames");
  std::vector<float> out(size_t(right_-left_)*(bottom_-top_));size_t dest=0;
  for(int y=top_;y<bottom_;y++) for(int x=left_;x<right_;x++) {
   const size_t i=size_t(y)*w_+x;
   if(count_[i]!=uint32_t(used_)) throw std::runtime_error("invalid_overlap");
   out[dest++]=sum_[i]/count_[i];
  }
  return out;
 }
};
}
