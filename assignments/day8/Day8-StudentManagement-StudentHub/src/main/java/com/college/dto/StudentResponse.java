package com.college.dto; import java.util.*; public record StudentResponse(Long id,String name,Double cgpa,Long departmentId,String department,Set<String> courses) {}
