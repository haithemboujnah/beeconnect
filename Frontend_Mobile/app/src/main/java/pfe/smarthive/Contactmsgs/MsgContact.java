package pfe.smarthive.Contactmsgs;

import java.io.Serializable;

public class MsgContact implements Serializable {
    private Long id;
    private long senderId;
    private long recepientid;
    private String text;
    private String date;
    private boolean isDateHeader;
    private long timestamp;

    public MsgContact(long senderId, long recepientid, String text) {
        this.senderId = senderId;
        this.recepientid = recepientid;
        this.text = text;
    }

    public Long getId() {
        return id;
    }

    public long getSenderId() {
        return senderId;
    }

    public long getRecepientid() {
        return recepientid;
    }

    public String getText() {
        return text;
    }

    public String getDate() {
        return date;
    }

    public boolean isDateHeader() {
        return isDateHeader;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
