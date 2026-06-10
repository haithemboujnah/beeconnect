package beeconnect.service;

import java.util.List;
import beeconnect.entities.Capteur;

public interface CapteursService {
	Capteur addCapteur(Long rucheId,Capteur capteur);
	List<Capteur> findCapteursByRucheId(Long rucheId);
	List<Capteur> findAllCapteurs();
}
