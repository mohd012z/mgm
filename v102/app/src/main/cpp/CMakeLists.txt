cmake_minimum_required(VERSION 3.22.1)
project(mgm_native LANGUAGES CXX)
add_library(mgm_native SHARED bridge.cpp)
target_compile_features(mgm_native PRIVATE cxx_std_17)
