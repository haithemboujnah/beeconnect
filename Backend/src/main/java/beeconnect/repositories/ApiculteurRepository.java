package beeconnect.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import beeconnect.entities.Apiculteur;

public interface ApiculteurRepository extends JpaRepository<Apiculteur, Long> {
	List<Apiculteur> findByStatus(boolean status);
}
