package com.beautyconnect.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.beautyconnect.entities.Role;

import lombok.NonNull;


// record will automatically generate
//Constructor with all fields
//Getter/accessor methods
//equals()	
//hashCode()
//toString()

public record UserResponse(
	    long id,
	    String name,
	    String email,
	    String phone,
	    Role role,
	    LocalDateTime createdOn
	) {

	
	}