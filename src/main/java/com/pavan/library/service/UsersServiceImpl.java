package com.pavan.library.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pavan.library.entity.Users;
import com.pavan.library.repository.UsersRepository;

@Service
@Transactional
public class UsersServiceImpl implements UsersService {

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public Users getUserByEmail(String email) {
        Users user = usersRepository.findByEmail(email);
        if (user == null) {
            throw new NoSuchElementException("User not found with email: " + email);
        }
        return sanitize(user);
    }

    @Override
    public Users getUserById(int id) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException("User not found with id: " + id));
        return sanitize(user);
    }

    @Override
    public List<Users> getAllUsers() {
        return usersRepository.findAll()
                .stream()
                .map(this::sanitize)
                .collect(Collectors.toList());
    }

    @Override
    public Users updateUserByEmail(String email, Users updatedUser) {

        Users existing = usersRepository.findByEmail(email);
        if (existing == null) {
            throw new NoSuchElementException("User not found");
        }

        // ✅ Update allowed fields only
        if (updatedUser.getName() != null) {
            existing.setName(updatedUser.getName());
        }

        if (updatedUser.getPassword() != null &&
            !updatedUser.getPassword().isBlank()) {

            existing.setPassword(
                    passwordEncoder.encode(updatedUser.getPassword())
            );
        }

        // ❌ Never modify email or role
        Users saved = usersRepository.save(existing);
        return sanitize(saved);
    }

    @Override
    public void deleteUser(int id) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException("User not found"));
        usersRepository.delete(user);
    }

    /**
     * ✅ Create a SAFE COPY for API response
     * Prevents Hibernate from updating DB with null password
     */
    private Users sanitize(Users user) {
        Users safe = new Users();
        safe.setId(user.getId());
        safe.setName(user.getName());
        safe.setEmail(user.getEmail());
        safe.setRole(user.getRole());
        safe.setMobile(user.getMobile());
        safe.setPassword(null); // only in response copy
        return safe;
    }
}
