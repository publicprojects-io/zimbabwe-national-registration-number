# An alternative to the Makefile:
#   cmake -S . -B build/cmake && cmake --build build/cmake && ctest --test-dir build/cmake
cmake_minimum_required(VERSION 3.16)
project(zimbabwe_national_registration_number LANGUAGES C)

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_C_EXTENSIONS OFF)

add_library(zimbabwe_national_registration_number STATIC src/zimbabwe_national_registration_number.c)
target_include_directories(zimbabwe_national_registration_number PUBLIC ${CMAKE_CURRENT_SOURCE_DIR}/include)
if(NOT MSVC)
  target_compile_options(zimbabwe_national_registration_number PRIVATE -Wall -Wextra -Wpedantic -Werror -Wconversion -Wsign-conversion)
endif()

include(CTest)
if(BUILD_TESTING)
  add_executable(test_zimbabwe_national_registration_number tests/test_zimbabwe_national_registration_number.c)
  target_link_libraries(test_zimbabwe_national_registration_number PRIVATE zimbabwe_national_registration_number)
  if(NOT MSVC)
    target_compile_options(test_zimbabwe_national_registration_number PRIVATE -Wall -Wextra -Wpedantic -Werror -Wconversion -Wsign-conversion)
  endif()
  add_test(NAME test_zimbabwe_national_registration_number COMMAND test_zimbabwe_national_registration_number)
endif()
