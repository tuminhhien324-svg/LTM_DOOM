package vn.edu.ltm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "DEMO_SESSIONS")
public class DemoSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "topic_no", nullable = false)
    private Integer topicNo;

    @Column(name = "topic_name", nullable = false, length = 120)
    private String topicName;

    @Column(name = "run_by", nullable = false, length = 100)
    private String runBy = "Web User";

    @Column(name = "mode", nullable = false, length = 20)
    private String mode = "WEB";

    @Column(name = "status", nullable = false, length = 20)
    private String status = "DONE";

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt = LocalDateTime.now();

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    @Column(name = "note", length = 500)
    private String note;

    public DemoSession() {}

    public DemoSession(int topicNo, String topicName, String runBy, String mode) {
        this.topicNo = topicNo;
        this.topicName = topicName;
        this.runBy = (runBy == null || runBy.isBlank()) ? "Web User" : runBy.trim();
        this.mode = (mode == null || mode.isBlank()) ? "WEB" : mode.trim();
        this.status = "DONE";
        this.startedAt = LocalDateTime.now();
        this.endedAt = this.startedAt;
    }

    public Long getId() { return id; }
    public Integer getTopicNo() { return topicNo; }
    public void setTopicNo(Integer topicNo) { this.topicNo = topicNo; }
    public String getTopicName() { return topicName; }
    public void setTopicName(String topicName) { this.topicName = topicName; }
    public String getRunBy() { return runBy; }
    public void setRunBy(String runBy) { this.runBy = runBy; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getEndedAt() { return endedAt; }
    public void setEndedAt(LocalDateTime endedAt) { this.endedAt = endedAt; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
