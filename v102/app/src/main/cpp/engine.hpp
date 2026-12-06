#pragma once
#include <array>
#include <cstdint>
#include <mutex>
struct Engine {
 std::mutex lock; uint64_t cursor=0; bool enabled=true;
 std::array<unsigned,8> script{5,11,4,7,3,7,4,6};
 struct Record {uint64_t seq; unsigned total;}; std::array<Record,256> ring{}; uint64_t count=0;
 static uint32_t jump(uint32_t s,uint64_t n){uint32_t a=1664525,c=1013904223;while(n){if(n&1)s=a*s+c;c=(a+1)*c;a=a*a;n>>=1;}return s;}
 std::array<unsigned,8> nextEight(){std::lock_guard<std::mutex> g(lock);std::array<unsigned,8> out{};for(unsigned i=0;i<8;i++)out[i]=script[(cursor+i)%script.size()];return out;}
 unsigned preview(){std::lock_guard<std::mutex> g(lock);return script[cursor%script.size()];}
 unsigned commit(){std::lock_guard<std::mutex> g(lock);auto v=script[cursor%script.size()];++cursor;if(enabled){ring[count%ring.size()]={count,v};++count;}return v;}
 void trace(bool on){std::lock_guard<std::mutex> g(lock);enabled=on;}
 uint64_t traces(){std::lock_guard<std::mutex> g(lock);return count;}
};
