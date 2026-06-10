package beeconnect.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import beeconnect.entities.Capteur;

public interface CapteursRepository extends JpaRepository<Capteur, Long> {
	List<Capteur> findByRucheRucheId(Long rucheId);
}
