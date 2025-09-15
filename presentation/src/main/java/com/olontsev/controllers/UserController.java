package com.olontsev.controllers;

import com.olontsev.contracts.UserService;
import com.olontsev.dto.UserDto;
import com.olontsev.entities.HairColor;
import com.olontsev.entities.User;
import com.olontsev.mapper.GlobalMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@Tag(name = "User Management", description = "API for managing users")
public class UserController {
    private final UserService _userService;
    private final GlobalMapper _mapper;

    public UserController(UserService userService, GlobalMapper mapper) {
        _userService = userService;
        _mapper = mapper;
    }

    @Operation(summary = "Create a new user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid request")
    })
    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto) {
        User created = _userService.createUser(
                userDto.getLogin(),
                userDto.getName(),
                userDto.getAge(),
                userDto.isMale(),
                HairColor.valueOf(userDto.getHairColor().name())
        );
        return ResponseEntity.ok(_mapper.userToDto(created));
    }

    @Operation(summary = "Get user by login")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User found"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{login}")
    public ResponseEntity<UserDto> getUser(@PathVariable String login) {
        User user = _userService.getUserInfo(login);
        return ResponseEntity.ok(_mapper.userToDto(user));
    }

    @Operation(summary = "Add a friend to user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Friend added successfully"),
            @ApiResponse(responseCode = "404", description = "User or friend not found")
    })
    @PostMapping("/friends/{login}/add/{friendLogin}")
    public ResponseEntity<Void> addFriend(@PathVariable String login, @PathVariable String friendLogin) {
        _userService.addFriend(login, friendLogin);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Remove a friend from user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Friend removed successfully"),
            @ApiResponse(responseCode = "404", description = "User or friend not found")
    })
    @DeleteMapping("/friends/{login}/remove/{friendLogin}")
    public ResponseEntity<Void> removeFriend(@PathVariable String login, @PathVariable String friendLogin) {
        _userService.removeFriend(login, friendLogin);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Get friend list of a user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Friend list retrieved"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/friends/{login}")
    public ResponseEntity<Set<UserDto>> getFriends(@PathVariable String login) {
        Set<UserDto> friends = _userService.getFriendList(login)
                .stream()
                .map(_mapper::userToDto)
                .collect(Collectors.toSet());
        return ResponseEntity.ok(friends);
    }

    @Operation(summary = "Get all users with optional filters")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Users retrieved")
    })
    @GetMapping
    public ResponseEntity<Set<UserDto>> getUsers(
            @RequestParam(required = false) Boolean male,
            @RequestParam(required = false) HairColor hairColor) {
        Set<UserDto> users = _userService.getUsers(male, hairColor);
        return ResponseEntity.ok(users);
    }
}