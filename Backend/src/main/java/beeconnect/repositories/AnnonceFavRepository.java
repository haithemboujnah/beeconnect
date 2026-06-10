package beeconnect.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import beeconnect.entities.AnnonceFav;

public interface AnnonceFavRepository extends JpaRepository<AnnonceFav, Long>{
	List<AnnonceFav> findByApiculteurApiId(Long apiId);
	AnnonceFav findByAnnonceid(Long annonceid);
}
