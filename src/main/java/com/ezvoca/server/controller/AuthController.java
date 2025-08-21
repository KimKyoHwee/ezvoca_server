package com.ezvoca.server.controller;

import com.ezvoca.server.entity.User;
import com.ezvoca.server.security.JwtTokenProvider;
import com.ezvoca.server.security.UserPrincipal;
import com.ezvoca.server.security.oauth2.OAuth2UserInfo;
import com.ezvoca.server.security.oauth2.OAuth2UserInfoFactory;
import com.ezvoca.server.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/oauth/{provider}")
    public ResponseEntity<?> authenticateOAuth2User(
            @PathVariable String provider,
            @RequestBody Map<String, Object> oauthData) {
        
        try {
            // Extract OAuth2 user info from the request body
            OAuth2UserInfo oAuth2UserInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(provider, oauthData);
            
            if (oAuth2UserInfo.getEmail() == null || oAuth2UserInfo.getEmail().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email not found from OAuth2 provider"));
            }
            
            // Find or create user
            User user = userService.findOrCreateUser(
                oAuth2UserInfo.getEmail(),
                oAuth2UserInfo.getName(),
                provider,
                oAuth2UserInfo.getId(),
                oAuth2UserInfo.getImageUrl()
            );
            
            // Generate JWT token
            String token = jwtTokenProvider.generateTokenFromUserId(
                user.getId(), 
                user.getEmail(), 
                user.getName()
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "name", user.getName(),
                "provider", user.getProvider(),
                "profileImageUrl", user.getProfileImageUrl()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Authentication failed: " + e.getMessage()));
        }
    }
    
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "User not authenticated"));
        }
        
        User user = userService.findById(userPrincipal.getId());
        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "User not found"));
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("user", Map.of(
            "id", user.getId(),
            "email", user.getEmail(),
            "name", user.getName(),
            "provider", user.getProvider(),
            "profileImageUrl", user.getProfileImageUrl(),
            "createdAt", user.getCreatedAt()
        ));
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        if (userPrincipal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "User not authenticated"));
        }
        
        // Generate new token
        String token = jwtTokenProvider.generateTokenFromUserId(
            userPrincipal.getId(),
            userPrincipal.getEmail(),
            userPrincipal.getName()
        );
        
        return ResponseEntity.ok(Map.of("token", token));
    }
    
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        // Since we're using stateless JWT tokens, logout is essentially
        // handled on the client side by removing the token
        return ResponseEntity.ok(Map.of("message", "Logout successful"));
    }
}