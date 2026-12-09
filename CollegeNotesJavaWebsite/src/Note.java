public class Note {
    private final long id;
    private final String subject;
    private final String topic;
    private final String content;
    private final String uploadedBy;
    private final String uploaderId;

    public Note(long id, String subject, String topic, String content,
                String uploadedBy, String uploaderId) {
        this.id = id;
        this.subject = subject;
        this.topic = topic;
        this.content = content;
        this.uploadedBy = uploadedBy;
        this.uploaderId = uploaderId;
    }

    public long getId() { return id; }
    public String getSubject() { return subject; }
    public String getTopic() { return topic; }
    public String getContent() { return content; }
    public String getUploadedBy() { return uploadedBy; }
    public String getUploaderId() { return uploaderId; }
}
