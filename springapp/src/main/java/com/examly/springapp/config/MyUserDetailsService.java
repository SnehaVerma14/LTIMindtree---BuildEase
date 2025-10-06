package com.examly.springapp.config;


import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.stereotype.Service;

import com.examly.springapp.exceptions.EmailNotFoundException;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.UserRepo;

@Service
public class MyUserDetailsService implements UserDetailsService {

    UserRepo repo;  

    public MyUserDetailsService(UserRepo repo){
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws EmailNotFoundException {
        User user = repo.findByEmail(email);
        if (user == null)
            throw new EmailNotFoundException("Email not found");
        return new UserPrinciple(user);
    }

}
