package beeconnect.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import beeconnect.entities.Agriculteur;
import beeconnect.entities.Annonce;
import beeconnect.entities.AnnonceFav;
import beeconnect.service.AgriculteurService;
import beeconnect.service.AnnonceFavService;
import beeconnect.service.AnnonceService;

import java.util.List;

@RestController
@RequestMapping("/annonce")
@CrossOrigin(origins = "http://localhost:8080")
public class AnnonceController {

	private final AnnonceService annonceService;
	private final AgriculteurService agriculteurService;
    @Autowired
    private AnnonceFavService annonceFavService;
	
	public AnnonceController(AnnonceService annonceService,AgriculteurService agriculteurService,AnnonceFavService annonceFavService) {
		super();
		this.annonceService = annonceService;
		this.agriculteurService = agriculteurService;
		this.annonceFavService = annonceFavService;
	}
	
		@GetMapping
	    public ResponseEntity<List<Annonce>> getAllAnnonces() {
	        List<Annonce> annonces = annonceService.getAllAnnonceByDateDesc();
	        return new ResponseEntity<>(annonces, HttpStatus.OK);
	    }

	    @GetMapping("/{id}")
	    public ResponseEntity<Annonce> getAnnonceById(@PathVariable Long id) {
	        Annonce annonce = annonceService.findAnnonceById(id);
	        if (annonce == null) {
	            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	        }
	        return new ResponseEntity<>(annonce, HttpStatus.OK);
	    }

	    
	    @PostMapping(path = "createAnnonce/{agriId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	    public ResponseEntity<Annonce> createAnnonce(
	            @RequestPart("title") String title,
	            @RequestPart("description") String description,
	            @RequestPart("date") String date,
	            @RequestPart("image") MultipartFile image,
	            @PathVariable Long agriId) {
	    	
	        Agriculteur agriculteur = agriculteurService.getAgriculteurById(agriId);
	        if (agriculteur == null) {
	            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	        }

	        try {
	            Annonce annonce = new Annonce();
	            annonce.setTitle(title);
	            annonce.setDescription(description);
	            annonce.setDate(date);
	            String originalFileName = image.getOriginalFilename();
	            annonce.setImage(originalFileName);
	            annonce.setAgriculteur(agriculteur);

	            Annonce createdAnnonce = annonceService.createAnnonce(annonce, agriId);

	            if (createdAnnonce != null) {
	                return new ResponseEntity<>(createdAnnonce, HttpStatus.CREATED);
	            } else {
	                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	            }
	        } catch (Exception ex) {
	            ex.printStackTrace();
	            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
	        }
	    }

	    
	    
	    @PutMapping(path = "/updateAnnonce/{annonceId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	    public ResponseEntity<Annonce> updateAnnonce(
	            @PathVariable Long annonceId, 
	            @RequestPart("title") String title,
	            @RequestPart("description") String description,
	            @RequestPart(value = "image", required = false) MultipartFile image) {

	        try {
	            Annonce existingAnnonce = annonceService.getAnnonceById(annonceId);

	            if (existingAnnonce == null) {
	                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
	            }

	            existingAnnonce.setTitle(title);
	            existingAnnonce.setDescription(description);

	            if (image != null) {
	                String originalFileName = image.getOriginalFilename();
	                existingAnnonce.setImage(originalFileName);
	            }

	            Annonce updatedAnnonce = annonceService.updateAnnonce(existingAnnonce);

	            
	            AnnonceFav existingAnnonceFav = annonceFavService.findAnnonceFavByAnnonceId(annonceId);
	            if (existingAnnonceFav != null) {
	                existingAnnonceFav.setTitle(title);
	                existingAnnonceFav.setDescription(description);
	                if (image != null) {
	                    String originalFileName = image.getOriginalFilename();
	                    existingAnnonceFav.setImage(originalFileName);
	                }
	                annonceFavService.updateAnnonceFav(existingAnnonceFav);
	            }
	            if (updatedAnnonce != null) {
	                return new ResponseEntity<>(updatedAnnonce, HttpStatus.OK);
	            } else {
	                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	            }
	        } catch (Exception ex) {
	            ex.printStackTrace();
	            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
	        }
	    }


	    
	    @DeleteMapping("/deleteAnnonce/{id}")
	    public void deleteAnnonce(@PathVariable Long id) {
	        annonceService.deleteAnnonce(id);
	        annonceFavService.deleteAnnonceFavByAnnonceId(id);
	    }

	    @GetMapping("/byagri/{agriId}")
	    public ResponseEntity<List<Annonce>> getAnnoncesByAgriculteurId(@PathVariable Long agriId) {
	        List<Annonce> annonces = annonceService.findAnnoncesByAgriculteurId(agriId);
	        return new ResponseEntity<>(annonces, HttpStatus.OK);
	    }
	    
	    @GetMapping("/search/{title}")
	    public ResponseEntity<List<Annonce>> getAnnouncementsByName(@PathVariable String title) {
	        List<Annonce> announcements = annonceService.findAnnoncesByTitle(title);

	        if (!announcements.isEmpty()) {
	            return ResponseEntity.ok(announcements);
	        } else {
	            return ResponseEntity.notFound().build();
	        }
	    }


}

	
	