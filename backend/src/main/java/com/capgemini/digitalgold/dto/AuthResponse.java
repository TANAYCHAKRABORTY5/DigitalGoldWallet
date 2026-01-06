package com.capgemini.digitalgold.dto;

import lombok.Data;

@Data
//@AllArgsConstructor
public class AuthResponse {

    private String token;

    private String tokenType ="Bearer";

    public AuthResponse(String token){
        this.token = token;
    }
}
