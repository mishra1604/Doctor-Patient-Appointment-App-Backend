package com.patientHandler.org.controller;

import com.patientHandler.org.service.UsersService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/patientHandler/v1")
@Validated
public class patientHandlerController {
    private final UsersService usersService;

    @GetMapping("/findUserByName")
    public ResponseEntity<List> findUsersByName(@RequestParam String name) {
        log.info("User Name to search: {}", name);
        return ResponseEntity.ok().body(usersService.findmatchingNames(name));
    }

    @GetMapping("/findbyemail")
    public ResponseEntity<Object> findByEmail(@RequestParam String email) {
        log.info("Email to search: {}", email);
        return ResponseEntity.ok().body(usersService.findByEmail(email));
    }
}
