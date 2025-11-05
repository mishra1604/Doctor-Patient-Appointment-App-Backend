package com.patientHandler.org.service;

import com.patientHandler.org.entity.User;
import com.patientHandler.org.enums.Role;
import com.patientHandler.org.repository.UsersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
        Optional<User> optionalUser = usersRepository.findUserByEmail(email);
        if (optionalUser.isPresent()) {
            return optionalUser.get();
        }
        throw new IllegalArgumentException("Invalid User Email Provided: " + email);
    }

    public User findByEmailAndRole(String email, Role role) {
        return usersRepository.findUserByEmailAndRole(email, role);
    }

    public User createUser(User userDetails) {
        try {
            if (!usersRepository.findUserByEmail(userDetails.getEmail()).isPresent()) {
                usersRepository.save(userDetails);
                log.info("User name: {} with email: {} saved successfully", userDetails.getFullName(), userDetails.getEmail());
                return userDetails;
            } else {
                throw new IllegalArgumentException("User with this email already exists: " + userDetails.getEmail());
            }
        } catch (DataIntegrityViolationException e) {
            log.error("Data base constraint violation while creating a user: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid user data or duplicate email: " + e.getMessage());
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public User updateUser(Map<String, String> updatedProfile) {
        User oldUserDetails = findByEmail(updatedProfile.get("email"));
        User newUser = new User();
        newUser.setId(oldUserDetails.getId());
        newUser.setEmail(updatedProfile.get("email"));
        newUser.setPasswordHash(updatedProfile.get("password"));
        newUser.setRole(oldUserDetails.getRole());
        newUser.setFullName(updatedProfile.get("fullName"));
        newUser.setPhoneNumber(updatedProfile.get("phoneNumber"));
        newUser.setCreatedAt(oldUserDetails.getCreatedAt());

        usersRepository.save(newUser);
        log.info("Updated User details with the email: {}", newUser.getEmail());
        return newUser;
    }

    public void deleteUser(User userDetails) {
        try {
            usersRepository.delete(userDetails);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
