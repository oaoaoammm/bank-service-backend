package com.olontsev.contracts;

import com.olontsev.dto.UserDto;
import com.olontsev.entities.HairColor;
import com.olontsev.entities.User;

import java.util.Set;

public interface UserService {
    void addFriend(String login, String friendLogin);

    void removeFriend(String login, String friendLogin);

    Set<User> getFriendList(String login);

    User getUserInfo(String login);

    User createUser(String login, String name, int age, boolean isMale, HairColor hairColor);

    Set<UserDto> getUsers(Boolean male, HairColor hairColor);
}