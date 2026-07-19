package com.notix.user.service;

import com.notix.user.repository.UserRepository;
import com.notix.user.entity.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String name , String email){
      User user = new User(name , email);
      return userRepository.save(user);
    }
}
