package beeconnect.service;

import java.util.List;
import org.springframework.security.core.userdetails.UserDetailsService;

import beeconnect.entities.User;



public interface UserService extends UserDetailsService{

    List<User> findByEmailAndPassword(String email, String plaintextPassword);

    User createUser(User utilisateur);
    User findByEmail(String email);
    List<User> getAllUtilisateurs();
    void updatePasswordByEmail(String email, String newPassword);
    boolean checkEmailExistence(String email);
}
