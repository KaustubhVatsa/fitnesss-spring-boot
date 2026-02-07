package com.fitness.userservice.service;


import com.fitness.userservice.dto.RegisterRequest;
import com.fitness.userservice.dto.UserResponse;
import com.fitness.userservice.exception.CustomerAlreadyExistsException;
import com.fitness.userservice.helper.Mapper;
import com.fitness.userservice.model.User;

import com.fitness.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    public UserResponse getUserProfile(String userId) {
    User user = userRepository.findByKeycloakId(userId).orElseThrow(()->new RuntimeException("User not found !!"));
    return Mapper.userToUserResponse(user);
    }

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            User existingUser = userRepository.findByEmail(request.getEmail());
            return Mapper.userToUserResponse(existingUser);
        }
        User user= Mapper.requestToUser(request);
        userRepository.save(user);
        return Mapper.userToUserResponse(user);
    }

    public Boolean validateUserId(String userId) {
        return userRepository.existsByKeycloakId(userId);
    }
}
