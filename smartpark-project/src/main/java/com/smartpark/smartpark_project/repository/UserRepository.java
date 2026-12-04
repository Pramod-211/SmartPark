package com.smartpark.smartpark_project.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartpark.smartpark_project.entity.User;


public interface UserRepository extends JpaRepository<User,Long> {

	Optional<User>  findByEmail(String email);
	
	 boolean existsByEmail(String email);
	
}
