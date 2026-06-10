package beeconnect.entities;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Entity
public class MsgContact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private long senderId;
    private long recepientid;
    private String text;
    private String date;
    private boolean isDateHeader;
    private long timestamp;
    
	public long getSenderId() {
		return senderId;
	}
	public void setSenderId(long senderId) {
		this.senderId = senderId;
	}
	public long getRecepientid() {
		return recepientid;
	}
	public void setRecepientid(long recepientid) {
		this.recepientid = recepientid;
	}
	public String getText() {
		return text;
	}
	public void setText(String text) {
		this.text = text;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}
	public boolean isDateHeader() {
		return isDateHeader;
	}
	public void setDateHeader(boolean isDateHeader) {
		this.isDateHeader = isDateHeader;
	}
	public long getTimestamp() {
		return timestamp;
	}
	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}
    
    
    
}
