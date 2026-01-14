package com.pavan.library.service;
import java.util.List;
import com.pavan.library.entity.Users;

public interface UsersService {

    Users getUserByEmail(String email);

    Users getUserById(int id);

    List<Users> getAllUsers();

    Users updateUserByEmail(String email, Users updatedUser);

    void deleteUser(int id);
}
