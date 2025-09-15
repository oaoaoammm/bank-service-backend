package com.olontsev.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private String login;
    private String name;
    private String pincode;
    private int age;
    private boolean isMale;
    private HairColorDto hairColor;
    private Set<String> friends;
}
