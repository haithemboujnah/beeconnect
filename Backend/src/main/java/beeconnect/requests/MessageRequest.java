package beeconnect.requests;

public class MessageRequest {
    private long senderId;
    private long recipientId;
    private String text;
    
	public long getSenderId() {
		return senderId;
	}
	public void setSenderId(long senderId) {
		this.senderId = senderId;
	}
	public long getRecipientId() {
		return recipientId;
	}
	public void setRecipientId(long recipientId) {
		this.recipientId = recipientId;
	}
	public String getText() {
		return text;
	}
	public void setText(String text) {
		this.text = text;
	}

    // Getters and setters
}

