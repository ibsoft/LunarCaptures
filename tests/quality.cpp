#include "../app/src/main/cpp/quality.hpp"
#include <cassert>
#include <vector>
#include <algorithm>
#include <iostream>
int main() {
 std::vector<uint8_t> p(64*64,100);
 auto q=lunar::quality(p.data(),p.size(),64,64,235);
 assert(q[0]==0 && q[1]==0 && q[2]==100 && q[3]==0 && q[4]==0 && q[105]==4096);
 for(int y=0;y<64;y++) for(int x=0;x<64;x++) p[y*64+x]=x;
 q=lunar::quality(p.data(),p.size(),64,64,235);
 assert(q[0]==0 && q[1]==64 && std::abs(q[2]-31.5)<1e-10);
 std::vector<uint8_t> impulse(25,0);impulse[12]=255;
 q=lunar::quality(impulse.data(),impulse.size(),5,5,235);
 assert(std::abs(q[0]-144500)<1e-9 && q[1]==173400 && q[4]==.04);
 // Independent reference: explicitly convolve all kernels, then two-pass population variance.
 uint32_t rng=12345;
 for(auto& v:p) { rng=1664525*rng+1013904223;v=rng>>24; }
 const int kl[9]={0,1,0,1,-4,1,0,1,0},kx[9]={-1,0,1,-2,0,2,-1,0,1},ky[9]={-1,-2,-1,0,0,0,1,2,1};
 std::vector<long double> lap;long double energy=0,mean=0;
 for(int y=1;y<63;y++) for(int x=1;x<63;x++) {
  long double l=0,gx=0,gy=0;int k=0;
  for(int j=-1;j<=1;j++) for(int i=-1;i<=1;i++,k++) { int v=p[(y+j)*64+x+i];l+=kl[k]*v;gx+=kx[k]*v;gy+=ky[k]*v; }
  lap.push_back(l);mean+=l;energy+=gx*gx+gy*gy;
 }
 mean/=lap.size();long double variance=0;for(auto l:lap) variance+=(l-mean)*(l-mean);variance/=lap.size();energy/=lap.size();
 q=lunar::quality(p.data(),p.size(),64,64,235);
 assert(std::abs(q[0]-variance)/variance<1e-10 && std::abs(q[1]-energy)/energy<1e-10);
 std::vector<uint8_t> blurred(p.size());
 for(int y=0;y<64;y++) for(int x=0;x<64;x++) {
  int sum=0;for(int j=-1;j<=1;j++) for(int i=-1;i<=1;i++) sum+=p[std::clamp(y+j,0,63)*64+std::clamp(x+i,0,63)];
  blurred[y*64+x]=sum/9;
 }
 auto b=lunar::quality(blurred.data(),blurred.size(),64,64,235);
 assert(b[0]<q[0] && b[1]<q[1]);
 bool rejected=false;try { lunar::quality(p.data(),p.size()-1,64,64,255); } catch(const std::invalid_argument&) { rejected=true; } assert(rejected);
 rejected=false;try { lunar::quality(p.data(),p.size(),64,64,256); } catch(const std::invalid_argument&) { rejected=true; } assert(rejected);
 std::cout<<"Native quality: constant, ramp, impulse, independent random reference, blur ranking and invalid bounds passed\n";
}
