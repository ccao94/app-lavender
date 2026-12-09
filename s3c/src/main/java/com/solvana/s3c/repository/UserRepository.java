package com.solvana.s3c.repository;

import com.solvana.s3c.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
