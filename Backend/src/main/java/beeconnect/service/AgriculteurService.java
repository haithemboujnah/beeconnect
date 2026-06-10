package beeconnect.service;

import beeconnect.entities.Agriculteur;

public interface AgriculteurService {
	Agriculteur createAgriculteur(Agriculteur agriculteur);
	void updateAgriculteurById(Long agriId, Agriculteur updatedAgriculteur);
	Agriculteur getAgriculteurById(Long agriculteurId);
}
