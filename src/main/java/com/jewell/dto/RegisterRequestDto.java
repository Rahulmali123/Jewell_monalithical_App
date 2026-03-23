package com.jewell.dto;

import java.util.Set;

import lombok.Data;

@Data
public class RegisterRequestDto 
{
    private String name;
    private String email;
    private String password;
    private Set<String> roles; // role names like APP_OWNER, SHOP_OWNER, KARIGAR
}
