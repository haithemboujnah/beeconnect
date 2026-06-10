package beeconnect.service;

import java.util.List;

import beeconnect.entities.AnnonceFav;

public interface AnnonceFavService {

	public AnnonceFav addAnnonceFav(Long apiculteurId, Long agriculteurId, AnnonceFav annonceFav);
	public void deleteAnnonceFavByAnnonceId(Long annonceid);
    public List<AnnonceFav> findByApiculteurId(Long apiId);
    public AnnonceFav updateAnnonceFav(AnnonceFav updatedAnnonceFav);
    public AnnonceFav findAnnonceFavByAnnonceId(Long annonceId);
}
