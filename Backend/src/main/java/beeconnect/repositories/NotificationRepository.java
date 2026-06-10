package beeconnect.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import beeconnect.entities.Notification;

public interface NotificationRepository extends JpaRepository <Notification, Long>{
	List<Notification> findByApiculteurApiIdOrderByDateDesc(Long apiculteurId);
	long countByApiculteurApiId(long apiculteurId);
}
