package beeconnect.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import beeconnect.entities.MsgContact;
import beeconnect.requests.MessageRequest;
import beeconnect.service.MsgContactService;

@RestController
@RequestMapping("/msg")
@CrossOrigin(origins = "http://localhost:8080")
public class MsgContactController {

    @Autowired
    private MsgContactService msgContactService;

    @PostMapping("/add")
    public void addMessage(@RequestBody MessageRequest messageRequest) {
        msgContactService.addMessage(messageRequest.getSenderId(), messageRequest.getRecipientId(), messageRequest.getText());
    }
    
    @GetMapping("/{userId}")
    public List<MsgContact> getMessagesForUser(@PathVariable long userId) {
        return msgContactService.getMessagesForUser(userId);
    }
    
    @GetMapping("/{userId}/{otherPartyId}")
    public List<MsgContact> getMessagesForUser2(@PathVariable long userId, @PathVariable long otherPartyId) {
        return msgContactService.getMessagesForUser2(userId, otherPartyId);
    }
    
}