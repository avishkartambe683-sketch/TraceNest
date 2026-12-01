package com.tracenest.backend.Subscription.controller;

import com.tracenest.backend.Notification.service.NotificationDeliveryService;
import com.tracenest.backend.Subscription.dto.SendOtpRequest;
import com.tracenest.backend.Subscription.dto.SubscribeRequest;
import com.tracenest.backend.Subscription.dto.VerifyOtpRequest;
import com.tracenest.backend.Subscription.service.OTPService;
import com.tracenest.backend.Subscription.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/subscribe")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final OTPService otpService;
    private final NotificationDeliveryService deliveryService;

    @PostMapping("/send-otp")
    public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpRequest request) {
        String otp = otpService.generateOtp(request.getMobileNumber());
        String text = "Your TraceNest verification OTP is: " + otp;
        deliveryService.sendSms(request.getMobileNumber(), text);
        return ResponseEntity.ok(Map.of("message", "OTP sent successfully"));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        boolean isValid = otpService.verifyOtp(request.getMobileNumber(), request.getOtp());
        if (isValid) {
            otpService.setVerified(request.getMobileNumber());
            return ResponseEntity.ok(Map.of("message", "OTP verified successfully"));
        } else {
            throw new com.tracenest.backend.Common.exception.CustomException(
                    400, "Bad Request", "INVALID_OTP", "Invalid or expired OTP. Please verify your code and try again.");
        }
    }

    @PostMapping
    public ResponseEntity<?> subscribe(@Valid @RequestBody SubscribeRequest request) {
        subscriptionService.subscribe(request);
        return ResponseEntity.ok(Map.of("message", "Subscribed successfully"));
    }
}
