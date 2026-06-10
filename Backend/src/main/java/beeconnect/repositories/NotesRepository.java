package beeconnect.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import beeconnect.entities.Notes;

@Repository
public interface NotesRepository extends JpaRepository<Notes, Long> {
	List<Notes> findByRuche_RucheIdOrderByDateDesc(Long rucheId);
}
