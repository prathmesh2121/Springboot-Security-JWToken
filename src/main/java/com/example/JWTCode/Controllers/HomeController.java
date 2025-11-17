package com.example.JWTCode.Controllers;

import com.example.JWTCode.Models.User;
import com.example.JWTCode.Services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/home")
public class HomeController
{
    @Autowired
    private UserService userService;




    @GetMapping("/users")
    public List<User> getUsers()
    {
        System.out.println("getting users...");
        return userService.getUsers();
    }

    

}
