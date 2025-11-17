package com.example.JWTCode.Models;


import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter
@ToString
@Builder
public class JWTRequest
{
    private String password;
    private String email;
}

