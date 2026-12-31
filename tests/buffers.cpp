#include <cassert>
#include "../app/src/main/cpp/lunar.cpp"

int main() {
    auto count = [](long long bytes,int w,int h) {
        return Java_io_lunarcaptures_Studio_bufferCount(nullptr,nullptr,bytes,w,h);
    };
    assert(count(268435456,3840,2160)==2);
    assert(count(11,1,1)==0);
    assert(count(12,1,1)==1);
    assert(count(12,0,1)==0);
    assert(count(-1,1,1)==0);
    assert(count(268435456,2147483647,2147483647)==0);
}
