package com.pavan.library.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.pavan.library.entity.Users;
import com.pavan.library.service.UsersService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    @Autowired
    private UsersService usersService;

    /**
     * 🔐 Get currently logged-in user
     * URL: GET /api/users/me
     * Header: Authorization: Bearer <JWT>
     */
    @GetMapping("/me")
    public Users getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            // ✅ CORRECT RESPONSE
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated"
            );
        }

        String email = authentication.getName();
        return usersService.getUserByEmail(email);
    }
    /**
     * 👮 Admin-only: Get all users
     * URL: GET /api/users
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Users> getAllUsers() {
        return usersService.getAllUsers();
    }

    /**
     * 👮 Admin-only: Get user by ID
     * URL: GET /api/users/{id}
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Users getUserById(@PathVariable int id) {
        return usersService.getUserById(id);
    }

    /**
     * 👤 Update own profile
     * URL: PUT /api/users/me
     */
    @PutMapping("/me")
    public Users updateMyProfile(
            Authentication authentication,
            @RequestBody @Valid Users updatedUser) {

        String email = authentication.getName();
        return usersService.updateUserByEmail(email, updatedUser);
    }

    /**
     * 👮 Admin-only: Delete user
     * URL: DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUser(@PathVariable int id) {
        usersService.deleteUser(id);
    }
}
