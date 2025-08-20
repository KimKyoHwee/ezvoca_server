package com.ezvoca.server.service;

import com.ezvoca.server.entity.User;
import com.ezvoca.server.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
    
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    public Optional<User> findByProviderAndProviderId(String provider, String providerId) {
        return userRepository.findByProviderAndProviderId(provider, providerId);
    }
    
    public User createUser(String email, String name, String provider, String providerId, String profileImageUrl) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setProvider(provider);
        user.setProviderId(providerId);
        user.setProfileImageUrl(profileImageUrl);
        
        return userRepository.save(user);
    }
    
    public User updateUser(User user) {
        return userRepository.save(user);
    }
    
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    public User findOrCreateUser(String email, String name, String provider, String providerId, String profileImageUrl) {
        Optional<User> existingUser = findByProviderAndProviderId(provider, providerId);
        
        if (existingUser.isPresent()) {
            User user = existingUser.get();
            // Update user info in case it changed
            user.setName(name);
            user.setProfileImageUrl(profileImageUrl);
            return updateUser(user);
        } else {
            return createUser(email, name, provider, providerId, profileImageUrl);
        }
    }
}