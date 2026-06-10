package beeconnect.service;

import java.util.List;

import beeconnect.entities.Annonce;

public interface AnnonceService {

	 List<Annonce> getAllAnnonce();
	 
	 List<Annonce> getAllAnnonceByDateDesc();

	 Annonce createAnnonce(Annonce ann, Long id);
	 
	 Annonce updateAnnonce(Annonce ann);

	 void deleteAnnonce(Long id);

	 Annonce findAnnonceById(Long id);
	 
	 List<Annonce> findAnnoncesByAgriculteurId(Long agriId);
	 
	 Annonce getAnnonceById(Long id);
	 
	 List<Annonce> findAnnoncesByTitle(String title);

}
