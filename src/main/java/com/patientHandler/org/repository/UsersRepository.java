package com.patientHandler.org.repository;

import com.patientHandler.org.entity.User;
import com.patientHandler.org.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UsersRepository extends JpaRepository<User, Integer> {

    @Query("SELECT c FROM User c WHERE c.fullName = :name")
    List<User> findUsersByName(String name);

    @Query("SELECT c FROM User c WHERE c.role = :role")
    List<User> findUsersByRole(String roleName);

    @Query("SELECT c FROM User c WHERE c.email = :email")
    Optional<User> findUserByEmail(String email);

    @Query("SELECT c FROM User c WHERE c.email = :email and c.role = :role")
    User findUserByEmailAndRole(String email, Role role);
}
