package beeconnect.controllers;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import beeconnect.entities.Ruche;
import beeconnect.service.RucheService;

@RestController
@RequestMapping("/ruche")
@CrossOrigin(origins = "http://localhost:8080")
public class RucheController {
	
	private final RucheService rucheService;
	
	public RucheController(RucheService rucheService) {
		super();
		this.rucheService = rucheService;
	}	
	

	@GetMapping
	public List<Ruche> getAllRuche() {
		return rucheService.getAllRuche() ;
	}
	
	
    @PostMapping("createRuche/{apiId}")
    public ResponseEntity<Ruche> createRuche(@RequestBody Ruche ruche, @PathVariable Long apiId) {
    	Ruche createdRuche = rucheService.createRuche(ruche, apiId);
        if (createdRuche != null) {
            return new ResponseEntity<>(createdRuche, HttpStatus.CREATED); 
        } else {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
    }
    
    
    @PutMapping("/updateRuche/{id}")
    public ResponseEntity<Ruche> updateRuche(@PathVariable Long id, @RequestBody Ruche updatedruche) {
    	Ruche savedRuche = rucheService.updateRuche(id, updatedruche);

        if (savedRuche != null) {
            return new ResponseEntity<>(savedRuche, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
									
	
	@DeleteMapping(path = "/deleteRuche/{id}")
	public void deleteRuche(@PathVariable Long id) {
		rucheService.deleteRuche(id);
	}
	

	@GetMapping("/{id}")
	public ResponseEntity<Ruche> findRucheById(@PathVariable Long id) {
		Ruche utilisateur=rucheService.findRucheById(id);
	   if(utilisateur==null) {
		   return new ResponseEntity<Ruche>(HttpStatus.NO_CONTENT);
	   }else {
		   return new ResponseEntity<Ruche>(utilisateur,HttpStatus.OK);
	   }
	    
	}
	
	
    @GetMapping("/byapi/{apiculteurId}")
    public List<Ruche> getRuchesByApiculteurId(@PathVariable Long apiculteurId) {
        return rucheService.findRuchesByApiculteurId(apiculteurId);
    }
	
}
