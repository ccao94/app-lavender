package com.solvana.s3c.service;

import com.solvana.s3c.entity.User;
import com.solvana.s3c.entity.UserStatus;
import com.solvana.s3c.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User " + id + " not found"));
    }

    @Transactional
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User " + id + " not found");
        }
        userRepository.deleteById(id);
    }

    @Transactional
    public User createUser(User user) {
        return userRepository.save(user);
    }

    @Transactional
    public User disableUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User " + id + " not found");
        }
        User userToDisable = getUser(id);
        userToDisable.setStatus(UserStatus.INACTIVE);
        return userRepository.save(userToDisable);
    }

    @Transactional
    public User enableUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User " + id + " not found");
        }
        User userToEnable = getUser(id);
        userToEnable.setStatus(UserStatus.ACTIVE);
        return userRepository.save(userToEnable);
    }

    @Transactional
    public User updateUser(Long id, User newData) {
        User existingUser = getUser(id);
        existingUser.setEmail(newData.getEmail());
        existingUser.setFullName(newData.getFullName());
        existingUser.setLastLoginAt(newData.getLastLoginAt());
        existingUser.setRegionId(newData.getRegionId());
        existingUser.setRole(newData.getRole());
        existingUser.setSiteId(newData.getSiteId());
        existingUser.setStatus(newData.getStatus());
        existingUser.setSupplierId(newData.getSupplierId());

        return userRepository.save(existingUser);
    }

}
