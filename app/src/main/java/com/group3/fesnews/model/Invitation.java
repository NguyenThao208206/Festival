package com.group3.fesnews.model;

public class Invitation {
    private String id;
    private String fesId;
    private String fesName;
    private long startDate;
    private String senderId;
    private String senderName;
    private String receiverEmail;
    private String status;

    public Invitation() {}

    public Invitation(String id, String fesId, String fesName, long startDate, String senderId, String senderName, String receiverEmail, String status) {
        this.id = id;
        this.fesId = fesId;
        this.fesName = fesName;
        this.startDate = startDate;
        this.senderId = senderId;
        this.senderName = senderName;
        this.receiverEmail = receiverEmail;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFesId() { return fesId; }
    public void setFesId(String fesId) { this.fesId = fesId; }
    public String getFesName() { return fesName; }
    public void setFesName(String fesName) { this.fesName = fesName; }
    public long getStartDate() { return startDate; }
    public void setStartDate(long startDate) { this.startDate = startDate; }
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getReceiverEmail() { return receiverEmail; }
    public void setReceiverEmail(String receiverEmail) { this.receiverEmail = receiverEmail; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
