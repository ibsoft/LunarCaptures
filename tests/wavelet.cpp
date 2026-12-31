#include "../app/src/main/cpp/wavelet.hpp"
#include <cassert>
#include <iostream>
#include <algorithm>
int main() {
 const int w=33,h=29;std::vector<float> input(w*h);uint32_t rng=72;
 for(auto& v:input) { rng=1664525*rng+1013904223;v=float(rng%10000)/40; }
 const std::array<float,6> unity={1,1,1,1,1,1},zero={0,0,0,0,0,0};
 auto output=lunar::wavelet(input,w,h,unity,zero);
 for(size_t i=0;i<input.size();i++) assert(std::abs(input[i]-output[i])<=1e-5);
 const std::array<float,6> gains={1.2f,.7f,1.1f,0,2,1},threshold={2,1,0,3,1,0};
 output=lunar::wavelet(input,w,h,gains,threshold);
 // Independent direct 2D 25-tap convolution, double precision throughout.
 std::vector<double> c(input.begin(),input.end()),sum(input.size(),0),smooth(input.size());
 const int k[5]={1,4,6,4,1};
 auto mirror=[](int x,int n) { while(x<0 || x>=n) x=x<0?-x:2*n-2-x;return x; };
 for(int level=0;level<6;level++) {
  int step=1<<level;
  for(int y=0;y<h;y++) for(int x=0;x<w;x++) {
   double v=0;for(int j=-2;j<=2;j++) for(int i=-2;i<=2;i++) v+=k[i+2]*k[j+2]*c[mirror(y+j*step,h)*w+mirror(x+i*step,w)]/256.;
   smooth[y*w+x]=v;
  }
  for(size_t i=0;i<c.size();i++) { double d=c[i]-smooth[i];sum[i]+=gains[level]*std::copysign(std::max(0.,std::abs(d)-threshold[level]),d); }
  c.swap(smooth);
 }
 double original=0,mean=0;for(size_t i=0;i<c.size();i++) { sum[i]+=c[i];mean+=sum[i];original+=input[i]; }
 const double offset=(original-mean)/c.size();double worst=0,outMean=0;
 for(size_t i=0;i<c.size();i++) { worst=std::max(worst,std::abs(output[i]-(sum[i]+offset)));outMean+=output[i]; }
 assert(worst<.0001);assert(std::abs(outMean-original)/c.size()<1e-5);
 auto constant=lunar::wavelet(std::vector<float>(w*h,123.5f),w,h,gains,threshold);for(auto v:constant) assert(v==123.5f);
 bool canceled=false;int calls=0;try { lunar::wavelet(input,w,h,unity,zero,[&] { return ++calls>5; }); } catch(const lunar::Cancelled&) { canceled=true; }assert(canceled);
 bool invalid=false;try { auto bad=unity;bad[2]=NAN;lunar::wavelet(input,w,h,bad,zero); } catch(const std::invalid_argument&) { invalid=true; }assert(invalid);
 std::cout<<"Wavelets: unity, constants, mean preservation, cancellation and independent 2D reference passed; max difference "<<worst<<"\n";
}
