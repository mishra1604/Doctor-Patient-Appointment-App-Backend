package com.patientHandler.org.repository;

import com.patientHandler.org.entity.Users;
import com.patientHandler.org.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UsersRepository extends JpaRepository<Users, Integer> {

    @Query("SELECT c FROM Users c WHERE c.fullName = :name")
    List<Users> findUsersByName(String name);

    @Query("SELECT c FROM Users c WHERE c.role = :role")
    List<Users> findUsersByRole(String roleName);

    @Query("SELECT c FROM Users c WHERE c.email = :email")
    Users findUserByEmail(String email);

    @Query("SELECT c FROM Users c WHERE c.email = :email and c.role = :role")
    Users findUserByEmailAndRole(String email, Role role);
}
