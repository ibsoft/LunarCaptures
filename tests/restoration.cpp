#include "../app/src/main/cpp/restoration.hpp"
#include <cassert>
#include <iostream>
int main() {
 const int w=9,h=7,n=w*h;const auto kernel=lunar::gaussian(1.1);const int radius=(kernel.size()-1)/2;
 // Independent dense operator, explicitly enumerating the reflected 2D kernel.
 auto reflect=[](int x,int length) { while(x<0 || x>=length) x=x<0?-x:2*length-2-x;return x; };
 std::vector<double> matrix(n*n,0),x(n),y(n),ax,aty,tmp;
 for(int row=0;row<n;row++) for(int dy=-radius;dy<=radius;dy++) for(int dx=-radius;dx<=radius;dx++) {
  const int column=reflect(row/w+dy,h)*w+reflect(row%w+dx,w);
  matrix[row*n+column]+=kernel[dy+radius]*kernel[dx+radius];
 }
 for(int i=0;i<n;i++) { x[i]=20+(i*29%101);y[i]=5+(i*17%43); }
 lunar::gaussianOperator(x,ax,tmp,w,h,kernel,false);lunar::gaussianOperator(y,aty,tmp,w,h,kernel,true);
 double dot1=0,dot2=0;
 for(int i=0;i<n;i++) {
  double forward=0,adjoint=0;for(int j=0;j<n;j++) { forward+=matrix[i*n+j]*x[j];adjoint+=matrix[j*n+i]*y[j]; }
  assert(std::abs(forward-ax[i])<1e-10 && std::abs(adjoint-aty[i])<1e-10);dot1+=ax[i]*y[i];dot2+=x[i]*aty[i];
 }
 assert(std::abs(dot1-dot2)/dot1<1e-12);
 std::vector<float> observed(ax.begin(),ax.end());std::vector<double> expected(observed.begin(),observed.end());
 double previous=1e100;
 for(int iteration=1;iteration<=12;iteration++) {
  std::vector<double> prediction(n,0),correction(n,0),norm(n,0);
  for(int i=0;i<n;i++) for(int j=0;j<n;j++) prediction[i]+=matrix[i*n+j]*expected[j];
  for(int j=0;j<n;j++) for(int i=0;i<n;i++) { correction[j]+=matrix[i*n+j]*observed[i]/prediction[i];norm[j]+=matrix[i*n+j]; }
  for(int j=0;j<n;j++) expected[j]*=correction[j]/norm[j];
  const auto actual=lunar::richardsonLucy(observed,w,h,1.1,iteration);
  for(int i=0;i<n;i++) assert(std::abs(actual[i]-expected[i])<1e-5);
  std::vector<double> candidate(actual.begin(),actual.end()),blurred;lunar::gaussianOperator(candidate,blurred,tmp,w,h,kernel,false);
  double objective=0;for(int i=0;i<n;i++) objective+=blurred[i]-observed[i]*std::log(blurred[i]);
  assert(objective<=previous+1e-6);previous=objective;
 }
 const int iw=96,ih=80;std::vector<double> truth(iw*ih);
 for(int yy=0;yy<ih;yy++) for(int xx=0;xx<iw;xx++) truth[yy*iw+xx]=100+35*std::sin(xx*.28)*std::cos(yy*.22)+55*std::exp(-((xx-45)*(xx-45)+(yy-36)*(yy-36))/15.);
 std::vector<double> blurred;lunar::gaussianOperator(truth,blurred,tmp,iw,ih,lunar::gaussian(1.2),false);
 const auto restored=lunar::richardsonLucy(std::vector<float>(blurred.begin(),blurred.end()),iw,ih,1.2,12);
 double before=0,after=0;for(size_t i=0;i<truth.size();i++) { before+=std::pow(truth[i]-blurred[i],2);after+=std::pow(truth[i]-restored[i],2); }
 assert(after<before*.15);
 for(float value:lunar::richardsonLucy(std::vector<float>(n,55.25f),w,h,1.1,8)) assert(std::abs(value-55.25)<1e-5);
 for(float value:lunar::richardsonLucy(std::vector<float>(n,0),w,h,1.1,8)) assert(value==0);
 bool canceled=false;int calls=0;try { lunar::richardsonLucy(observed,w,h,1.1,12,[&] { return ++calls>5; }); } catch(const lunar::Cancelled&) { canceled=true; }assert(canceled);
 bool invalid=false;try { auto bad=observed;bad[0]=-1;lunar::richardsonLucy(bad,w,h,1.1,12); } catch(const std::invalid_argument&) { invalid=true; }assert(invalid);
 std::cout<<"Restoration: dense operator/adjoint, RL agreement, monotonic objective, constants/zeros, cancellation passed. Blur MSE "<<before/truth.size()<<" -> "<<after/truth.size()<<"\n";
}
