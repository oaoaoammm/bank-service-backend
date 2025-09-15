package com.olontsev.mapper;

import com.olontsev.dto.AccountDto;
import com.olontsev.dto.HairColorDto;
import com.olontsev.dto.UserDto;
import com.olontsev.entities.Account;
import com.olontsev.entities.User;
import com.olontsev.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class GlobalMapper {
    private final UserRepository _userRepository;

    public GlobalMapper(UserRepository userRepository) {
        _userRepository = userRepository;
    }

    public UserDto userToDto(User user) {
        return new UserDto(
                user.getLogin(),
                user.getName(),
                user.getAge(),
                user.isMale(),
                HairColorDto.valueOf(user.getHairColor().name()),
                user.getFriends().stream()
                        .map(User::getLogin)
                        .collect(Collectors.toSet())
        );
    }

    public AccountDto accountToDto(Account account) {
        return new AccountDto(account.getId(), account.getBalance(), account.getLogin());
    }
}
