package com.patientHandler.org.service;

import com.patientHandler.org.entity.User;
import com.patientHandler.org.enums.Role;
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
        List<User> userList = usersRepository.findUsersByName(name);
        List<String> stringUsersList = new ArrayList<>();
        for (User user: userList) {
            stringUsersList.add(user.getFullName());
        }
        return stringUsersList;
    }

    public User findByEmail(String email) {
        return usersRepository.findUserByEmail(email);
    }

    public User findByEmailAndRole(String email, Role role) {
        return usersRepository.findUserByEmailAndRole(email, role);
    }

    public void createUser(User userDetails) {
        try {
            usersRepository.save(userDetails);
        } catch (Exception e) {
            log.error("Error occured in creating a new user" + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public void deleteUser(User userDetails) {
        try {
            usersRepository.delete(userDetails);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
