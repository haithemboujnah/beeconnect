package beeconnect.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import beeconnect.entities.Annonce;

public interface AnnonceRepository extends JpaRepository<Annonce, Long>{
	List<Annonce> findByAgriculteurAgriId(Long agriId);
	List<Annonce> findByTitleContaining(String title);
}
