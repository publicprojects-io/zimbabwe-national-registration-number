cmake_minimum_required(VERSION 3.16)

project(zimbabwe_national_registration_number
  VERSION 0.1.0
  DESCRIPTION "Validate the National Registration Number of Zimbabwe"
  HOMEPAGE_URL "https://github.com/publicprojects-io/zimbabwe-national-registration-number/tree/main/implementations/cpp"
  LANGUAGES CXX)

include(GNUInstallDirs)

# The header-only library: link publicprojects::zimbabwe_national_registration_number to get the include path and C++17.
add_library(zimbabwe_national_registration_number INTERFACE)
add_library(publicprojects::zimbabwe_national_registration_number ALIAS zimbabwe_national_registration_number)
target_include_directories(zimbabwe_national_registration_number INTERFACE
  $<BUILD_INTERFACE:${CMAKE_CURRENT_SOURCE_DIR}/include>
  $<INSTALL_INTERFACE:${CMAKE_INSTALL_INCLUDEDIR}>)
target_compile_features(zimbabwe_national_registration_number INTERFACE cxx_std_17)

# cmake --install puts the header and a package configuration in place, so that
# find_package(zimbabwe_national_registration_number CONFIG REQUIRED) provides publicprojects::zimbabwe_national_registration_number.
install(TARGETS zimbabwe_national_registration_number EXPORT zimbabwe_national_registration_number-targets)
install(DIRECTORY include/ DESTINATION ${CMAKE_INSTALL_INCLUDEDIR})
install(EXPORT zimbabwe_national_registration_number-targets
  FILE zimbabwe_national_registration_numberConfig.cmake
  NAMESPACE publicprojects::
  DESTINATION ${CMAKE_INSTALL_LIBDIR}/cmake/zimbabwe_national_registration_number)

# The tests build only when this is the top-level project, not when it is fetched by another.
if(CMAKE_SOURCE_DIR STREQUAL CMAKE_CURRENT_SOURCE_DIR)
  option(BUILD_TESTING "Build the tests" ON)
  if(BUILD_TESTING)
    enable_testing()
    add_executable(test_zimbabwe_national_registration_number tests/test_zimbabwe_national_registration_number.cpp tests/second_unit.cpp)
    target_link_libraries(test_zimbabwe_national_registration_number PRIVATE publicprojects::zimbabwe_national_registration_number)
    set_target_properties(test_zimbabwe_national_registration_number PROPERTIES CXX_EXTENSIONS OFF)
    if(MSVC)
      target_compile_options(test_zimbabwe_national_registration_number PRIVATE /W4 /WX /utf-8)
    else()
      target_compile_options(test_zimbabwe_national_registration_number PRIVATE -Wall -Wextra -Wpedantic -Werror -Wconversion -Wsign-conversion -Wshadow)
    endif()
    add_test(NAME test_zimbabwe_national_registration_number COMMAND test_zimbabwe_national_registration_number)
  endif()
endif()
