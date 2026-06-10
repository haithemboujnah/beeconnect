package beeconnect.controllers;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import beeconnect.entities.Notification;
import beeconnect.service.NotificationService;

@RestController
@RequestMapping("/notif")
public class NotificationController {
	
	@Autowired
    private NotificationService notificationService;

    
    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping("/add/{apiculteurId}")
    public Notification createNotificationByApiculteurId(@PathVariable("apiculteurId") long apiculteurId, @RequestBody Notification notification) {
        return notificationService.createNotificationByApiculteurId(apiculteurId, notification);
    }

    @GetMapping("/all/{apiculteurId}")
    public List<Notification> getNotificationsByApiculteurId(@PathVariable("apiculteurId") long apiculteurId) {
        return notificationService.getNotificationsByApiculteurId(apiculteurId);
    }
    
    @GetMapping("/count/{apiculteurId}")
    public long countNotificationsByApiculteurId(@PathVariable("apiculteurId") long apiculteurId) {
        return notificationService.countNotificationsByApiculteurId(apiculteurId);
    }
}
