#pragma once
#include "wavelet.hpp"
namespace lunar {
inline std::vector<double> gaussian(double sigma) {
 if(!std::isfinite(sigma) || sigma<.4 || sigma>4) throw std::invalid_argument("psf_sigma");
 const int radius=int(std::ceil(3*sigma));std::vector<double> kernel(2*radius+1);double sum=0;
 for(int i=-radius;i<=radius;i++) { kernel[i+radius]=std::exp(-.5*i*i/(sigma*sigma));sum+=kernel[i+radius]; }
 for(auto& value:kernel) value/=sum;
 return kernel;
}
inline void gaussianAxis(const std::vector<double>& input,std::vector<double>& output,int w,int h,const std::vector<double>& kernel,bool horizontal,bool transpose,const std::function<bool()>& cancelled) {
 const int radius=(kernel.size()-1)/2;
 output.assign(input.size(),0);
 for(int y=0;y<h;y++) {
  if(y%16==0 && cancelled()) throw Cancelled();
  for(int x=0;x<w;x++) {
   const size_t index=size_t(y)*w+x;
   for(int k=-radius;k<=radius;k++) {
    const int xx=horizontal?reflect101(x+k,w):x,yy=horizontal?y:reflect101(y+k,h);
    const size_t sample=size_t(yy)*w+xx;
    if(transpose) output[sample]+=kernel[k+radius]*input[index];
    else output[index]+=kernel[k+radius]*input[sample];
   }
  }
 }
}
inline void gaussianOperator(const std::vector<double>& input,std::vector<double>& output,std::vector<double>& temporary,int w,int h,const std::vector<double>& kernel,bool transpose,const std::function<bool()>& cancelled=[] { return false; }) {
 if(w<3 || h<3 || w>3840 || h>2160 || input.size()!=size_t(w)*h || kernel.empty() || kernel.size()>25 || kernel.size()%2!=1) throw std::invalid_argument("operator_dimensions");
 // A = By Bx; A^T = Bx^T By^T. Reflection duplicates make A generally non-self-adjoint.
 gaussianAxis(input,temporary,w,h,kernel,!transpose,transpose,cancelled);
 gaussianAxis(temporary,output,w,h,kernel,transpose,transpose,cancelled);
}
inline std::vector<float> richardsonLucy(const std::vector<float>& input,int w,int h,double sigma,int iterations,const std::function<bool()>& cancelled=[] { return false; }) {
 if(w<3 || h<3 || w>3840 || h>2160 || input.size()!=size_t(w)*h || iterations<1 || iterations>30) throw std::invalid_argument("restoration_bounds");
 const auto kernel=gaussian(sigma);
 if(cancelled()) throw Cancelled();
 std::vector<double> observed(input.begin(),input.end());bool nonzero=false;
 for(auto value:observed) { if(!std::isfinite(value) || value<0 || value>1e6) throw std::invalid_argument("restoration_pixels");nonzero|=value>0; }
 if(!nonzero) return input;
 std::vector<double> estimate(observed),model,ratio(input.size(),1),back,normalization,temporary;
 gaussianOperator(ratio,normalization,temporary,w,h,kernel,true,cancelled);
 for(auto& value:estimate) value=std::max(value,1e-6);
 for(int iteration=0;iteration<iterations;iteration++) {
  if(cancelled()) throw Cancelled();
  gaussianOperator(estimate,model,temporary,w,h,kernel,false,cancelled);
  for(size_t i=0;i<observed.size();i++) ratio[i]=observed[i]/std::max(model[i],1e-12);
  gaussianOperator(ratio,back,temporary,w,h,kernel,true,cancelled);
  for(size_t i=0;i<observed.size();i++) {
   if(i%65536==0 && cancelled()) throw Cancelled();
   if(normalization[i]<=1e-12) throw std::runtime_error("invalid_adjoint_normalization");
   estimate[i]*=back[i]/normalization[i];
   if(!std::isfinite(estimate[i]) || estimate[i]<0 || estimate[i]>1e6) throw std::runtime_error("unstable_restoration");
  }
 }
 return std::vector<float>(estimate.begin(),estimate.end());
}
}
