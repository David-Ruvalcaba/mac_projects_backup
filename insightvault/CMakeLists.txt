cmake_minimum_required(VERSION 3.10)
project(InsightVault)

set(CMAKE_CXX_STANDARD 17)

include_directories(${PROJECT_SOURCE_DIR}/external/Crow)

add_executable(server
    src/main.cpp
)