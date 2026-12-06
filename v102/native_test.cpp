#include "app/src/main/cpp/engine.hpp"
#include <cassert>
#include <thread>
#include <vector>
int main(){Engine e;uint32_t s=1;for(unsigned i=0;i<100000;i++){assert(Engine::jump(1,i)==s);s=s*1664525u+1013904223u;assert(e.preview()==e.commit());}std::vector<std::thread> ts;for(int i=0;i<4;i++)ts.emplace_back([&]{for(int j=0;j<10000;j++)e.commit();});for(auto &t:ts)t.join();assert(e.traces()==140000);for(uint64_t i=e.count-256;i<e.count;i++)assert(e.ring[i%256].seq==i);e.trace(false);e.commit();assert(e.traces()==140000);}
