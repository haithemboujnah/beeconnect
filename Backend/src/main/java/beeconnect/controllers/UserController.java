package beeconnect.controllers;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import beeconnect.entities.Agriculteur;
import beeconnect.entities.Apiculteur;
import beeconnect.entities.User;
import beeconnect.requests.EmailAndPasswordRequest;
import beeconnect.security.SecurityConstraints;
import beeconnect.service.AgriculteurService;
import beeconnect.service.ApiculteurService;
import beeconnect.service.UserService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "http://localhost:8080")
public class UserController {
	
	private final UserService userService;
	private final AgriculteurService agriculteurService;
	private final ApiculteurService apiculteurService;

	
	public UserController(UserService userService, AgriculteurService agriculteurService,
			ApiculteurService apiculteurService) {
		super();
		this.userService = userService;
		this.agriculteurService = agriculteurService;
		this.apiculteurService = apiculteurService;
	}


	@GetMapping
	public  List<User> getAllUtilisateurs() {
		return userService.getAllUtilisateurs();
	}
	
	
	@PostMapping(path="/signupAGR")
	@CrossOrigin(origins = "http://localhost:8080")
	public ResponseEntity<Agriculteur> signupAgriculteur(@RequestBody Map<String, Object> request){
	    try {
	    	Agriculteur agriculteur = new Agriculteur();
		           
	        agriculteur.setNom((String) request.get("nom"));
	        agriculteur.setAdresse((String) request.get("adresse"));
	        agriculteur.setLignedecontact((String) request.get("lignedecontact"));
	        agriculteur.setType((String) request.get("type"));
	        
	        Agriculteur savedAgriculteur = agriculteurService.createAgriculteur(agriculteur);
	        
	        if (savedAgriculteur != null) {
	            User utilisateur = new User();
	            utilisateur.setAgriculteur(savedAgriculteur);
		        utilisateur.setEmail((String) request.get("email"));
		        utilisateur.setPassword((String) request.get("password"));
		        
	            userService.createUser(utilisateur);
	            System.out.print(utilisateur);
	        }
	        return new ResponseEntity<>(savedAgriculteur, HttpStatus.CREATED);
	    } catch (Exception ex) {ex.printStackTrace();
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

	
	@PostMapping(path = "/signupAPI")
	@CrossOrigin(origins = "http://localhost:8080")
	public ResponseEntity<?> signupApiculteur(@RequestBody Map<String, Object> request) {
	    try {
	    	List<String> errors = new ArrayList<>();

	    	if (!request.containsKey("nom")) {
	    	    errors.add("Veuillez saisir le champ 'nom'.");
	    	}

	    	if (!request.containsKey("prenom")) {
	    	    errors.add("Veuillez saisir le champ 'prenom'.");
	    	}

	    	if (!request.containsKey("numero")) {
	    	    errors.add("Veuillez saisir le champ 'numero'.");
	    	}

	    	if (!request.containsKey("email")) {
	    	    errors.add("Veuillez saisir le champ 'email'.");
	    	}

	    	if (!request.containsKey("password")) {
	    	    errors.add("Veuillez saisir le champ 'password'.");
	    	}

	    	if (!errors.isEmpty()) {
	    	    return ResponseEntity.badRequest().body(errors);
	    	}

	        Apiculteur apiculteur = new Apiculteur();
	        apiculteur.setNom((String) request.get("nom"));
	        apiculteur.setPrenom((String) request.get("prenom"));
	        apiculteur.setNumero((String) request.get("numero"));
	        apiculteur.setStatus(false);

	        Apiculteur savedApiculteur = apiculteurService.createApiculteur(apiculteur);

	        if (savedApiculteur != null) {
	            User utilisateur = new User();
	            utilisateur.setApiculteur(savedApiculteur);
	            utilisateur.setEmail((String) request.get("email"));
	            utilisateur.setPassword((String) request.get("password"));

	            userService.createUser(utilisateur);
	            System.out.print(utilisateur);
	        }

	        return new ResponseEntity<>(savedApiculteur, HttpStatus.CREATED);
	    } catch (Exception ex) {
	        ex.printStackTrace();
	        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
	    }
	}
	
	
	@PostMapping(path = "/login")
	@CrossOrigin(origins = "http://localhost:8080")
	public ResponseEntity<Map<String, Object>> findByEmailAndPassword(@RequestBody EmailAndPasswordRequest emailpassreq) {

	    List<User> users = userService.findByEmailAndPassword(emailpassreq.getEmail(), emailpassreq.getPassword());

	    if (users.isEmpty()) {
	        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	    } else {
	        User utilisateur = users.get(0);

	        if (utilisateur.getAgriculteur() != null) {
	            System.out.println("Login as Agriculteur: " + utilisateur.getAgriculteur().getNom());
	        } else if (utilisateur.getApiculteur() != null) {
	            System.out.println("Login as Apiculteur: " + utilisateur.getApiculteur().getNom());
	        }

	       
	        String token = generateJwtToken(utilisateur.getEmail());

	        Map<String, Object> responseBody = new HashMap<>();
	        responseBody.put("token", token);
	        responseBody.put("user", users);

	        return ResponseEntity.ok(responseBody);
	    }
	}
	
	private String generateJwtToken(String email) {
	    String token = Jwts.builder()
	            .setSubject(email)
	            .setExpiration(new Date(System.currentTimeMillis() + 9999999))  
	            .signWith(SignatureAlgorithm.HS512, SecurityConstraints.SECRET_JWT)
	            .compact();

	    System.out.println("Generated JWT Token: " + token);
	    return token;
	}
	


	@PutMapping("/updatepass/{email}/{newPassword}")
	public ResponseEntity<String> updatePasswordByEmail(
	        @PathVariable String email,
	        @PathVariable String newPassword) {

	    try {
	        userService.updatePasswordByEmail(email, newPassword);
	        return ResponseEntity.ok("Password and Confirm Password updated successfully!");
	    } catch (Exception e) {
	        e.printStackTrace();
	        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Internal Server Error.");
	    }
	}
	
	@PutMapping("upapi/{apiId}")
    public ResponseEntity<String> updateApiculteurById(@PathVariable Long apiId, @RequestBody Apiculteur updatedApiculteur) {
        try {
            apiculteurService.updateApiculteurById(apiId, updatedApiculteur);
            return new ResponseEntity<>("Apiculteur updated successfully", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
	@PutMapping("upagri/{agriId}")
    public ResponseEntity<String> updateAgriculteurById(@PathVariable Long agriId, @RequestBody Agriculteur updatedAgriculteur) {
        try {
            agriculteurService.updateAgriculteurById(agriId, updatedAgriculteur);
            return new ResponseEntity<>("Agriculteur updated successfully", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
	
    @GetMapping("/api")
    public List<Apiculteur> getAllApiculteurs() {
        return apiculteurService.findAllActiveApiculteurs();
    }
    
    @GetMapping("/checkEmail/{email}")
    public ResponseEntity<Void> checkEmailExistence(@PathVariable String email) {
        boolean emailExists = userService.checkEmailExistence(email);
        if (emailExists) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } else {
            return ResponseEntity.ok().build();
        }
    }
    
    @PutMapping("/activate/{id}")
    public ResponseEntity<Apiculteur> activateApiculteur(@PathVariable("id") Long apiculteurId) {
        Apiculteur updatedApiculteur = apiculteurService.changeStatusToTrue(apiculteurId);
        if (updatedApiculteur != null) {
            return new ResponseEntity<>(updatedApiculteur, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
    
    @PutMapping("/deactivate/{id}")
    public ResponseEntity<Apiculteur> deactivateApiculteur(@PathVariable("id") Long apiculteurId) {
        Apiculteur updatedApiculteur = apiculteurService.changeStatusToFalse(apiculteurId);
        if (updatedApiculteur != null) {
            return new ResponseEntity<>(updatedApiculteur, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
