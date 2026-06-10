package beeconnect.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import beeconnect.entities.User;


public interface UserRepository extends JpaRepository <User , Long>{

	public List<User> findByEmailAndPassword(String email,String password);	
    public User findByEmail(String email);
	public User findById(long id);
}
