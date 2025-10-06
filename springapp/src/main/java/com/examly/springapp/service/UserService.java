package com.examly.springapp.service;

import com.examly.springapp.model.LoginDTO;
import com.examly.springapp.model.User;
import com.examly.springapp.model.UserDTO;

public interface UserService {

    User createUser(User user);
    UserDTO getUserById(Long id);
    LoginDTO loginUser(LoginDTO credentials);  
    LoginDTO verifyLoginCode(String email, String code);
}
