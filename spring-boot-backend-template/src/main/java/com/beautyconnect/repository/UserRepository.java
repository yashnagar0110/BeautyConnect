package com.beautyconnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.beautyconnect.entities.User;

public interface UserRepository extends JpaRepository<User, Long> {
	boolean existsByEmail(String email);
}
