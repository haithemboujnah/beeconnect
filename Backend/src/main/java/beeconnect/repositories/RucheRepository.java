package beeconnect.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import beeconnect.entities.Ruche;

public interface RucheRepository extends JpaRepository<Ruche, Long> {
    List<Ruche> findByApiculteurApiId(Long apiId);
}
