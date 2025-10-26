package com.patientHandler.org.service;

import com.patientHandler.org.entity.Users;
import com.patientHandler.org.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UsersService {
    private final UsersRepository usersRepository;

    public List<String> findmatchingNames(String name) {
        List<Users> usersList = usersRepository.findUsersByName(name);
        List<String> stringUsersList = new ArrayList<>();
        for (Users user: usersList) {
            stringUsersList.add(user.getFullName());
        }
        return stringUsersList;
    }

    public Users findByEmail(String email) {
        return usersRepository.findUserByEmail(email);
    }
}
