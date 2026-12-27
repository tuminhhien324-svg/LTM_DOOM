package vn.edu.ltm.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "UDP_PING_LOGS")
public class UdpPingLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private DemoSession session;

    @Column(name = "target_ip", nullable = false, length = 64)
    private String targetIp;

    @Column(name = "target_port", nullable = false)
    private Integer targetPort;

    @Column(name = "payload_sent", nullable = false, length = 255)
    private String payloadSent;

    @Column(name = "payload_received", length = 255)
    private String payloadReceived;

    @Column(name = "rtt_ms", nullable = false, precision = 18, scale = 3)
    private BigDecimal rttMs = BigDecimal.ZERO;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "netstat_snapshot", columnDefinition = "NVARCHAR(MAX)")
    private String netstatSnapshot;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public DemoSession getSession() { return session; }
    public void setSession(DemoSession session) { this.session = session; }
    public String getTargetIp() { return targetIp; }
    public void setTargetIp(String targetIp) { this.targetIp = targetIp; }
    public Integer getTargetPort() { return targetPort; }
    public void setTargetPort(Integer targetPort) { this.targetPort = targetPort; }
    public String getPayloadSent() { return payloadSent; }
    public void setPayloadSent(String payloadSent) { this.payloadSent = payloadSent; }
    public String getPayloadReceived() { return payloadReceived; }
    public void setPayloadReceived(String payloadReceived) { this.payloadReceived = payloadReceived; }
    public BigDecimal getRttMs() { return rttMs; }
    public void setRttMs(BigDecimal rttMs) { this.rttMs = rttMs; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getNetstatSnapshot() { return netstatSnapshot; }
    public void setNetstatSnapshot(String netstatSnapshot) { this.netstatSnapshot = netstatSnapshot; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
