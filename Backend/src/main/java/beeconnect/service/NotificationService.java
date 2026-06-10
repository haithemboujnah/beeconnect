package beeconnect.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import beeconnect.entities.Apiculteur;
import beeconnect.entities.Notification;
import beeconnect.repositories.ApiculteurRepository;
import beeconnect.repositories.NotificationRepository;

import java.util.List;

@Service
public class NotificationService {
	
	@Autowired
    private NotificationRepository notificationRepository;
	@Autowired
	private ApiculteurRepository apiculteurRepository;

    
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public Notification createNotificationByApiculteurId(long apiculteurId, Notification notification) {
        Apiculteur apiculteur = apiculteurRepository.findById(apiculteurId)
                .orElseThrow(() -> new IllegalArgumentException("Apiculteur with ID " + apiculteurId + " not found"));
        notification.setApiculteur(apiculteur);
        return notificationRepository.save(notification);
    }
    
    public List<Notification> getNotificationsByApiculteurId(long apiculteurId) {
        return notificationRepository.findByApiculteurApiIdOrderByDateDesc(apiculteurId);
    }
    
    public long countNotificationsByApiculteurId(long apiculteurId) {
        return notificationRepository.countByApiculteurApiId(apiculteurId);
    }
}

