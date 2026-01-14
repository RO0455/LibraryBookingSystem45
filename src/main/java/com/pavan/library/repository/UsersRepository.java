package com.pavan.library.repository;


import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pavan.library.entity.Users;

public interface UsersRepository extends JpaRepository<Users, Integer>
{
	
	Users findByEmail(String email);
}
