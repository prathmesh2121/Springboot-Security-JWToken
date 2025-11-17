package com.example.JWTCode.Controllers;

import com.example.JWTCode.Models.JWTRequest;
import com.example.JWTCode.Models.JWTResponse;
import com.example.JWTCode.Security.JWTHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController
{
   @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private AuthenticationManager manager;

    @Autowired
    private JWTHelper jwtHelper;

    private Logger logger = LoggerFactory.getLogger(AuthController.class);

    public ResponseEntity<JWTResponse> login(@RequestBody JWTRequest request)
    {
        this.doAuthenticate(request.getEmail(), request.getPassword());

        UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());

        String token = this.jwtHelper.generateToken(userDetails);

        JWTResponse jwtResponse = JWTResponse.builder()
                .jwttoken(token)
                .username(userDetails.getUsername())
                .build();

        return new ResponseEntity<>(jwtResponse, HttpStatus.OK);
    }

    private void doAuthenticate(String email, String password)
    {
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(email, password);

        try{
            manager.authenticate(authentication);
        }
        catch(BadCredentialsException e)
        {
            throw new RuntimeException("Invalid Username or password !");
        }
    }
}
