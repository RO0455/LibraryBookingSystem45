package com.pavan.library.controller;

import com.pavan.library.entity.Users;
import com.pavan.library.service.UsersService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UsersService usersService;

    public AdminUserController(UsersService usersService) {
        this.usersService = usersService;
    }

    // 👮 Get all users
    @GetMapping
    public List<Users> getAllUsers() {
        return usersService.getAllUsers();
    }

    // 👮 Delete user
    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable int id) {
        usersService.deleteUser(id);
    }
}
