package vn.edu.ltm.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "TCP_MESSAGES")
public class TcpMessageLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private DemoSession session;

    @Column(name = "server_mode", nullable = false, length = 30)
    private String serverMode;

    @Column(name = "client_id", nullable = false, length = 50)
    private String clientId;

    @Column(name = "thread_name", length = 100)
    private String threadName;

    @Column(name = "remote_endpoint", length = 100)
    private String remoteEndpoint;

    @Column(name = "request_text", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String requestText;

    @Column(name = "response_text", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String responseText;

    @Column(name = "latency_ms", nullable = false, precision = 18, scale = 3)
    private BigDecimal latencyMs = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public DemoSession getSession() { return session; }
    public void setSession(DemoSession session) { this.session = session; }
    public String getServerMode() { return serverMode; }
    public void setServerMode(String serverMode) { this.serverMode = serverMode; }
    public String getClientId() { return clientId; }
    public void setClientId(String clientId) { this.clientId = clientId; }
    public String getThreadName() { return threadName; }
    public void setThreadName(String threadName) { this.threadName = threadName; }
    public String getRemoteEndpoint() { return remoteEndpoint; }
    public void setRemoteEndpoint(String remoteEndpoint) { this.remoteEndpoint = remoteEndpoint; }
    public String getRequestText() { return requestText; }
    public void setRequestText(String requestText) { this.requestText = requestText; }
    public String getResponseText() { return responseText; }
    public void setResponseText(String responseText) { this.responseText = responseText; }
    public BigDecimal getLatencyMs() { return latencyMs; }
    public void setLatencyMs(BigDecimal latencyMs) { this.latencyMs = latencyMs; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
