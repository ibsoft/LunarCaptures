#pragma once
#include <array>
#include <cmath>
#include <cstddef>
#include <cstdint>
#include <stdexcept>
namespace lunar {
// [Laplacian population variance, mean Sobel energy, mean Y, stddev Y, bright fraction, 256 histogram bins]
inline std::array<double,261> quality(const uint8_t* p,size_t length,int w,int h,int white) {
 if(!p || w<3 || h<3 || w>3840 || h>2160 || size_t(w)*h!=length || white<1 || white>255) throw std::invalid_argument("invalid_luminance");
 std::array<double,261> out{};
 double mean=0,m2=0,lmean=0,lm2=0,energy=0;size_t n=0,ln=0,bright=0;
 for(int y=0;y<h;y++) for(int x=0;x<w;x++) {
  const size_t i=size_t(y)*w+x;const int v=p[i];n++;
  const double delta=v-mean;mean+=delta/n;m2+=delta*(v-mean);
  out[5+v]++;bright+=v>=white;
  if(x==0 || y==0 || x==w-1 || y==h-1) continue;
  const double l=int(p[i-1])+p[i+1]+p[i-w]+p[i+w]-4*v;
  ln++;const double d=l-lmean;lmean+=d/ln;lm2+=d*(l-lmean);
  const double gx=-int(p[i-w-1])+p[i-w+1]-2*int(p[i-1])+2*int(p[i+1])-int(p[i+w-1])+p[i+w+1];
  const double gy=-int(p[i-w-1])-2*int(p[i-w])-int(p[i-w+1])+p[i+w-1]+2*int(p[i+w])+p[i+w+1];
  energy+=gx*gx+gy*gy;
 }
 out[0]=lm2/ln;out[1]=energy/ln;out[2]=mean;out[3]=std::sqrt(m2/n);out[4]=double(bright)/n;
 return out;
}
}
