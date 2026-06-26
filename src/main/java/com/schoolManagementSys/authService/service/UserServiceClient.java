package com.schoolManagementSys.authService.service;

import com.schoolManagementSys.authService.dto.PersonLookUpResponse;
import com.schoolManagementSys.authService.dto.PasswordResetNotificationRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "userService") // should add enrollmentService here cause studentNumber for login is coming from there
public interface UserServiceClient {
    @GetMapping("/api/persons/lookup/{identifier}")
    PersonLookUpResponse findByIdentifier(@RequestParam String identifier);


    @PostMapping("/api/persons/password-reset")
    void sendPasswordResetToken(@RequestBody PasswordResetNotificationRequest request);



//    @GetMapping("/api/students/by-student-number/{studentNumber}")
//    PersonLookUpResponse findByStudentNumber(
//            @PathVariable String studentNumber
//    );

}
