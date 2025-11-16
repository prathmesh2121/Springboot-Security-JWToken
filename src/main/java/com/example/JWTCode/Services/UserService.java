package com.example.JWTCode.Services;

import com.example.JWTCode.Models.User;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class UserService
{
    ArrayList<User> usersdata = new ArrayList<>();

    public UserService()
    {
        User u1 = new User(UUID.randomUUID().toString(), "Prathmesh Pawar", "prathmesh.pawar@amdocs.com");
        User u2 = new User(UUID.randomUUID().toString(), "Amit Sharma", "amit.sharma@amdocs.com");
        User u3 = new User(UUID.randomUUID().toString(), "Neha Kulkarni", "neha.kulkarni@amdocs.com");
        User u4 = new User(UUID.randomUUID().toString(), "Rohan Desai", "rohan.desai@amdocs.com");


        usersdata.add(u1);
        usersdata.add(u2);
        usersdata.add(u3);
        usersdata.add(u4);

    }
    public List<User> getUsers()
    {
        return usersdata;
    }


}
