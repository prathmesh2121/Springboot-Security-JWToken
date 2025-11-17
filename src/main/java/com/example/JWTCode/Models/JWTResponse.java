package com.example.JWTCode.Models;

import lombok.*;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Setter
@ToString
@Builder
public class JWTResponse
{
    private String jwttoken;
    private String username;
}
