#pragma once
#include <vector>
#include <cstdint>
#include <algorithm>
#include <array>
#include <functional>
#include <cmath>
#include <stdexcept>
namespace lunar {
struct Cancelled:std::runtime_error { Cancelled():std::runtime_error("processing_cancelled"){} };
inline int reflect101(int x,int n) { if(n<=1) return 0;const int period=2*(n-1);x%=period;if(x<0) x+=period;return x<n?x:period-x; }
inline std::vector<float> wavelet(std::vector<float> current,int w,int h,const std::array<float,6>& gain,const std::array<float,6>& threshold,const std::function<bool()>& cancelled=[] { return false; }) {
 if(w<3 || h<3 || w>3840 || h>2160 || current.size()!=size_t(w)*h) throw std::invalid_argument("wavelet_dimensions");
 for(int j=0;j<6;j++) if(!std::isfinite(gain[j]) || gain[j]<0 || gain[j]>3 || !std::isfinite(threshold[j]) || threshold[j]<0 || threshold[j]>12) throw std::invalid_argument("wavelet_parameters");
 auto check=[&] { if(cancelled()) throw Cancelled(); };check();
 double originalMean=0;for(auto v:current) { if(!std::isfinite(v) || std::abs(v)>1e6) throw std::invalid_argument("wavelet_pixels");originalMean+=v; }originalMean/=current.size();
 std::vector<float> horizontal(current.size()),next(current.size());std::vector<double> accumulated(current.size(),0);
 const double kernel[5]={1./16,4./16,6./16,4./16,1./16};
 for(int level=0;level<6;level++) {
  const int step=1<<level;check();
  for(int y=0;y<h;y++) {
   if(y%16==0) check();
   for(int x=0;x<w;x++) { double sum=0;for(int k=-2;k<=2;k++) sum+=kernel[k+2]*current[size_t(y)*w+reflect101(x+k*step,w)];horizontal[size_t(y)*w+x]=sum; }
  }
  for(int y=0;y<h;y++) {
   if(y%16==0) check();
   for(int x=0;x<w;x++) { double sum=0;for(int k=-2;k<=2;k++) sum+=kernel[k+2]*horizontal[size_t(reflect101(y+k*step,h))*w+x];next[size_t(y)*w+x]=sum; }
  }
  for(size_t i=0;i<current.size();i++) {
   if(i%65536==0) check();
   const double detail=double(current[i])-next[i];
   const double reduced=std::copysign(std::max(0.0,std::abs(detail)-threshold[level]),detail);
   accumulated[i]+=gain[level]*reduced;
  }
  current.swap(next);
 }
 double mean=0;for(size_t i=0;i<current.size();i++) { accumulated[i]+=current[i];mean+=accumulated[i]; }mean/=current.size();
 const double offset=originalMean-mean;
 for(size_t i=0;i<current.size();i++) { if(i%65536==0) check();current[i]=accumulated[i]+offset; }
 return current;
}
}
