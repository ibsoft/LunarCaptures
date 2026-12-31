#include "../app/src/main/cpp/stacking.hpp"
#include <cassert>
#include <iostream>
// Analytic intensity field avoids using the registration interpolator to create truth.
double scene(double x,double y) {
 return 110+32*std::sin(x*.19)+24*std::cos(y*.23)+19*std::sin(x*.071+y*.113)+35*std::exp(-((x-47)*(x-47)+(y-56)*(y-56))/110.0);
}
std::vector<uint8_t> frame(int w,int h,double dx,double dy) {
 std::vector<uint8_t> p(size_t(w)*h);for(int y=0;y<h;y++) for(int x=0;x<w;x++) p[size_t(y)*w+x]=std::clamp(int(std::round(scene(x-dx,y-dy))),0,255);return p;
}
int main() {
 const int w=128,h=96;auto ref=frame(w,h,0,0);
 double worst=0;
 for(const auto shift:std::vector<std::array<double,2>>{{0,0},{3,-2},{2.35,-1.7},{-4.4,3.2},{.5,.5}}) {
  auto moving=frame(w,h,shift[0],shift[1]);auto a=lunar::align(ref,moving,w,h,12);
  std::cout<<"shift "<<shift[0]<<","<<shift[1]<<" -> "<<a.dx<<","<<a.dy<<" NCC "<<a.correlation<<" reason "<<a.reason<<"\n";
  assert(a.accepted());worst=std::max(worst,std::max(std::abs(a.dx-shift[0]),std::abs(a.dy-shift[1])));assert(worst<.2);
 }
 auto largeRef=frame(1280,720,0,0);auto largeMoving=frame(1280,720,12.3,-9.4);
 const auto large=lunar::align(largeRef,largeMoving,1280,720,32);
 std::cout<<"Large shift "<<large.dx<<","<<large.dy<<" reason "<<large.reason<<"\n";
 assert(large.accepted() && std::abs(large.dx-12.3)<.2 && std::abs(large.dy+9.4)<.2);
 std::vector<uint8_t> constant(size_t(w)*h,55);assert(!lunar::align(constant,constant,w,h,12).accepted());
 lunar::Stack mean(constant,w,h,12);std::vector<uint8_t> other(constant.size(),56);mean.accumulate(other,0,0);
 for(auto value:mean.master()) assert(value==55.5f);
 lunar::Stack stack(ref,w,h,12);auto moving=frame(w,h,2.35,-1.7);auto a=stack.add(moving);assert(a.accepted());
 auto image=stack.master();auto info=stack.info();assert(info[4]==2 && info[2]<w && info[3]<h);
 double mse=0;size_t i=0;for(int y=0;y<info[3];y++) for(int x=0;x<info[2];x++,i++) { double d=image[i]-scene(x+info[0],y+info[1]);mse+=d*d; }
 mse/=image.size();assert(mse<1.0);
 bool bad=false;try { stack.accumulate(other,NAN,0); } catch(const std::invalid_argument&) { bad=true; }assert(bad);
 std::cout<<"Global registration worst error "<<worst<<" px; stacked MSE "<<mse<<" code-value squared\n";
}
