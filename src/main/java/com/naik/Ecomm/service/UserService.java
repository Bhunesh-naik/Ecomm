package com.naik.Ecomm.service;

import com.naik.Ecomm.model.User;
import com.naik.Ecomm.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;
    public User registerUser(User user) {
        try {
            User newUser= userRepository.save(user);
            System.out.println("user added in database");
            return newUser;
        }
        catch(Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public User loginUser(String email, String password) {
        //check if user is there or not
       User user= userRepository.findByEmail(email);
       if(user!=null && user.getPassword().equals(password)) {
           return user;
       }
       return null;//invalid credentails
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
