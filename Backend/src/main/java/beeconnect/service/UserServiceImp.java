	package beeconnect.service;
	
	import java.util.ArrayList;
	import java.util.Collections;
	import java.util.List;
	
	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.security.core.GrantedAuthority;
	import org.springframework.security.core.userdetails.UserDetails;
	import org.springframework.security.core.userdetails.UsernameNotFoundException;
	import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
	import org.springframework.stereotype.Service;

import beeconnect.entities.User;
import beeconnect.repositories.UserRepository;
	
	
	
	@Service
	public class UserServiceImp implements UserService{
	
		@Autowired 
		private UserRepository userRepository;
	    @Autowired
	    private BCryptPasswordEncoder bCryptPasswordEncoder;
	    
	    @Override
	    public List<User> findByEmailAndPassword(String email, String plaintextPassword) {
	    	User utilisateur = userRepository.findByEmail(email);
	
	        if (utilisateur != null && bCryptPasswordEncoder.matches(plaintextPassword, utilisateur.getPassword())) {
	            return Collections.singletonList(utilisateur);
	        }
	
	        return Collections.emptyList();
	    }
	
	    @Override
	    public User findByEmail(String email) {
	        return userRepository.findByEmail(email);
	    }
	
	    @Override
	    public User createUser(User utilisateur) {
	        String plainPassword = utilisateur.getPassword();
	        String encryptedPassword = bCryptPasswordEncoder.encode(plainPassword);
	        utilisateur.setPassword(encryptedPassword);
	        User savedUser = userRepository.save(utilisateur);
	        return savedUser;
	    }
	
	    @Override
	    public List<User> getAllUtilisateurs() {
	        return userRepository.findAll();
	    }
	    
	    
	    @Override
	    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
	        beeconnect.entities.User utilisateur = userRepository.findByEmail(email);

	        if (utilisateur == null) {
	            throw new UsernameNotFoundException("User not found with email: " + email);
	        }

	        List<GrantedAuthority> authorities = new ArrayList<>();

	        return new org.springframework.security.core.userdetails.User(
	                utilisateur.getEmail(),
	                utilisateur.getPassword(),
	                authorities
	        );
	    }
	    
	    @Override
	    public void updatePasswordByEmail(String email, String newPassword) {
	        User user = userRepository.findByEmail(email);

	        if (user != null) {
	        	
	            String encryptedPassword = bCryptPasswordEncoder.encode(newPassword);
	            user.setPassword(encryptedPassword);

	            userRepository.save(user);
	        }
	    }

	    @Override
	    public boolean checkEmailExistence(String email) {
	        User existingUser = userRepository.findByEmail(email);
	        return existingUser != null;
	    }
	}
