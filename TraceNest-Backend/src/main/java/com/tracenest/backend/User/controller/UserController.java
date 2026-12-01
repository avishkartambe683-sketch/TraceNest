package com.tracenest.backend.User.controller;

import com.tracenest.backend.Auth.security.UserDetailsImpl;
import com.tracenest.backend.Auth.service.AuthService;
import com.tracenest.backend.Common.dto.MessageResponse;
import com.tracenest.backend.User.dto.ChangePasswordRequest;
import com.tracenest.backend.User.dto.UpdateUserRequest;
import com.tracenest.backend.User.dto.UserDto;
import com.tracenest.backend.User.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService; // to re-use getCurrentUser

    @GetMapping
    public ResponseEntity<UserDto> getCurrentUser(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(authService.getCurrentUser(userDetails.getId()));
    }

    @PatchMapping
    public ResponseEntity<UserDto> updateUser(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                              @RequestBody UpdateUserRequest request) {
        return ResponseEntity.ok(userService.updateUser(userDetails.getId(), request));
    }

    @PostMapping("/avatar")
    public ResponseEntity<Map<String, String>> uploadAvatar(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                            @RequestParam("file") MultipartFile file) {
        String url = userService.uploadAvatar(userDetails.getId(), file);
        return ResponseEntity.ok(Map.of("avatarUrl", url));
    }

    @PostMapping("/change-password")
    public ResponseEntity<MessageResponse> changePassword(@AuthenticationPrincipal UserDetailsImpl userDetails,
                                                          @Valid @RequestBody ChangePasswordRequest request) {
        userService.changePassword(userDetails.getId(), request);
        return ResponseEntity.ok(new MessageResponse("Password updated."));
    }

    @DeleteMapping
    public ResponseEntity<MessageResponse> deleteAccount(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        userService.deleteUser(userDetails.getId());
        return ResponseEntity.ok(new MessageResponse("Account deleted successfully."));
    }
}
