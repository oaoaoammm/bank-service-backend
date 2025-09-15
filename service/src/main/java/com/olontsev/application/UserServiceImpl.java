package com.olontsev.application;

import com.olontsev.dto.UserDto;
import com.olontsev.exceptions.UserNotFoundException;
import com.olontsev.mapper.GlobalMapper;
import com.olontsev.repositories.UserRepository;
import com.olontsev.contracts.UserService;
import com.olontsev.entities.HairColor;
import com.olontsev.entities.User;

import org.springframework.stereotype.Service;


import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository _userRepository;
    private final GlobalMapper _mapper;
    private final EventProducer _eventProducer;


    public UserServiceImpl(UserRepository userRepository, GlobalMapper mapper, EventProducer eventProducer) {
        _userRepository = userRepository;
        _mapper = mapper;
        _eventProducer = eventProducer;
    }

    public void addFriend(String login, String friendLogin) {
        Optional<User> user = _userRepository.getUserByLogin(login);
        Optional<User> friendUser = _userRepository.getUserByLogin(friendLogin);

        if (user.isEmpty()) {
            throw new UserNotFoundException(login);
        }
        if (friendUser.isEmpty()) {
            throw new UserNotFoundException(friendLogin);
        }

        if (user.get().getLogin().equals(friendLogin)) {
            throw new IllegalArgumentException("Cannot add yourself as a friend");
        }
        if (user.get().getFriends().contains(friendUser.get())) {
            throw new IllegalArgumentException("Users are already friends");
        }
        user.get().addFriend(friendUser.get());
        friendUser.get().addFriend(user.get());
        _userRepository.save(user.get());
        _eventProducer.sendClientEvent(user.get().getLogin(), user);
        _userRepository.save(friendUser.get());
        _eventProducer.sendClientEvent(friendUser.get().getLogin(), friendUser);
    }

    public void removeFriend(String login, String friendLogin) {
        Optional<User> user = _userRepository.getUserByLogin(login);
        Optional<User> friendUser = _userRepository.getUserByLogin(friendLogin);

        if (user.isEmpty()) {
            throw new UserNotFoundException(login);
        }
        if (friendUser.isEmpty()) {
            throw new UserNotFoundException(friendLogin);
        }

        if (!user.get().getFriends().contains(friendUser.get())) {
            throw new IllegalArgumentException("Users are not friends");
        }

        user.get().getFriends().remove(friendUser.get());
        friendUser.get().getFriends().remove(user.get());

        _userRepository.save(user.get());
        _eventProducer.sendClientEvent(user.get().getLogin(), user);
        _userRepository.save(friendUser.get());
        _eventProducer.sendClientEvent(friendUser.get().getLogin(), friendUser);
    }

    public Set<User> getFriendList(String login) {
        Optional<User> user = _userRepository.getUserByLogin(login);
        if (user.isEmpty()) {
            throw new UserNotFoundException(login);
        }
        return user.get().getFriends();
    }

    public User getUserInfo(String login) {
        Optional<User> user = _userRepository.getUserByLogin(login);
        if (user.isEmpty()) {
            throw new UserNotFoundException(login);
        }
        return user.get();
    }

    public User createUser(String login, String name, int age, boolean isMale, HairColor hairColor) {
        User user = new User();
        user.setLogin(login);
        user.setName(name);
        user.setAge(age);
        user.setMale(isMale);
        user.setHairColor(hairColor);
        _userRepository.save(user);
        _eventProducer.sendClientEvent(user.getLogin(), user);
        return user;
    }

    public Set<UserDto> getUsers(Boolean male, HairColor hairColor) {
        List<User> users = _userRepository.findAll();

        return users.stream()
                .filter(u -> male == null || u.isMale() == male)
                .filter(u -> hairColor == null || u.getHairColor() == hairColor)
                .map(_mapper::userToDto)
                .collect(Collectors.toSet());
    }
}
