package com.solvana.s3c.controller;

import com.solvana.s3c.entity.User;
import com.solvana.s3c.service.UserService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService ;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @PostMapping
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }

    @PutMapping("/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }

    @PatchMapping("{id}/disable")
    public User disableUser(@PathVariable Long id) {
        return userService.disableUser(id);
    }

    @PatchMapping("{id}/enable")
    public User enableUser(@PathVariable Long id) {
        return userService.enableUser(id);
    }

}
