package beeconnect.repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import beeconnect.entities.MsgContact;

public interface MsgContactRepository extends JpaRepository<MsgContact, Long> {

	    @Query("SELECT m FROM MsgContact m " +
	           "WHERE (m.senderId = :userId OR m.recepientid = :userId) " +
	           "AND (m.senderId = :userId OR m.recepientid = :userId)")
	    List<MsgContact> findByUserIdAndOtherParty(@Param("userId") long userId);
	
	    @Query("SELECT m FROM MsgContact m " +
	    	       "WHERE (m.senderId = :userId AND m.recepientid = :otherPartyId) " +
	    	       "OR (m.senderId = :otherPartyId AND m.recepientid = :userId)")
	    	List<MsgContact> findByUserIdAndOtherParty2(@Param("userId") long userId, @Param("otherPartyId") long otherPartyId);


}

