package beeconnect.service;

import java.util.List;

import beeconnect.entities.Apiculteur;

public interface ApiculteurService {
	Apiculteur createApiculteur(Apiculteur apiculteur);
	void updateApiculteurById(Long apiId, Apiculteur updatedApiculteur);
	List<Apiculteur> findAllActiveApiculteurs();
	Apiculteur changeStatusToTrue(Long apiculteurId);
	Apiculteur changeStatusToFalse(Long apiculteurId);
}
