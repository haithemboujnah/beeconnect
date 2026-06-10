package pfe.smarthive.Grpmsgs;

import java.io.Serializable;

public class GpMessage implements Serializable {
    private long userId;
    private String username;
    private String text;
    private String date;
    private boolean isDateHeader;
    private String imageUrl;
    private long timestamp;
    private String messageKey;

    public GpMessage() {
    }

    // Constructor for date header
    public GpMessage(String date) {
        this.isDateHeader = true;
        this.date = date;
    }

    // Constructor for text messages
    public GpMessage(long userId, String username, String text, String date, boolean isDateHeader) {
        this.userId = userId;
        this.username = username;
        this.text = text;
        this.date = date;
        this.isDateHeader = isDateHeader;
        this.timestamp = System.currentTimeMillis();
        this.imageUrl = null;
    }

    // Constructor for image messages
    public GpMessage(long userId, String username, String date, boolean isDateHeader, String imageUrl) {
        this.userId = userId;
        this.username = username;
        this.text = null;
        this.date = date;
        this.isDateHeader = isDateHeader;
        this.timestamp = System.currentTimeMillis();
        this.imageUrl = imageUrl;
    }

    // Getters and setters

    public long getUserId() {
        return userId;
    }

    public String getText() {
        return text;
    }

    public String getUsername() {
        return username;
    }

    public String getDate() {
        return date;
    }

    public boolean isDateHeader() {
        return isDateHeader;
    }

    public void setDateHeader(boolean dateHeader) {
        isDateHeader = dateHeader;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getMessageKey() {
        return messageKey;
    }

    public void setMessageKey(String messageKey) {
        this.messageKey = messageKey;
    }
}
