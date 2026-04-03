package com.sms.service;

import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.data.domain.Page;
import com.sms.dto.UserDto;

public interface IUserService {

    UserDto createUser(UserDto userDto);

    UserDto getUserById(Long id);

    Page<UserDto> getAllUsers(Pageable pageable);

    UserDto updateUser(Long id, UserDto userDto);

    void deleteUser(Long id);

    UserDetails loadUserByUsername(String username);
    
}