package beeconnect.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import beeconnect.entities.MsgContact;
import beeconnect.repositories.MsgContactRepository;

@Service
public class MsgContactService {

    @Autowired
    private MsgContactRepository msgContactRepository;

    public void addMessage(long senderId, long recipientId, String text) {
        MsgContact msgContact = new MsgContact();
        msgContact.setSenderId(senderId);
        msgContact.setRecepientid(recipientId);
        msgContact.setText(text);
        msgContact.setTimestamp(System.currentTimeMillis());
        msgContactRepository.save(msgContact);
    }
    
    
   public List<MsgContact> getMessagesForUser(long userId) {
        return msgContactRepository.findByUserIdAndOtherParty(userId);
    }
    
    public List<MsgContact> getMessagesForUser2(long userId, long otherPartyId) {
        return msgContactRepository.findByUserIdAndOtherParty2(userId, otherPartyId);
    }
}
