package beeconnect.service;

import java.util.List;

import beeconnect.entities.Ruche;

public interface RucheService {
	 List<Ruche> getAllRuche();

	 Ruche createRuche(Ruche ruche, Long id);
	 
	 Ruche updateRuche(Long id, Ruche ruche);

	 void deleteRuche(Long id);

	 Ruche findRucheById(Long id);
	 
	 List<Ruche> findRuchesByApiculteurId(Long apiId);

	
}
