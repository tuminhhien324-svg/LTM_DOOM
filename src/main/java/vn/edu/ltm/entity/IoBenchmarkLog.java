package vn.edu.ltm.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "IO_BENCHMARK_LOGS")
public class IoBenchmarkLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private DemoSession session;

    @Column(name = "stream_type", nullable = false, length = 40)
    private String streamType;

    @Column(name = "file_name", nullable = false, length = 255)
    private String fileName;

    @Column(name = "file_size_bytes", nullable = false)
    private Long fileSizeBytes;

    @Column(name = "buffer_size_bytes", nullable = false)
    private Integer bufferSizeBytes = 0;

    @Column(name = "charset_name", length = 30)
    private String charsetName;

    @Column(name = "duration_ms", nullable = false, precision = 18, scale = 3)
    private BigDecimal durationMs;

    @Column(name = "speed_mb_s", nullable = false, precision = 18, scale = 3)
    private BigDecimal speedMbS;

    @Column(name = "integrity_ok", nullable = false)
    private Boolean integrityOk = true;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public DemoSession getSession() { return session; }
    public void setSession(DemoSession session) { this.session = session; }
    public String getStreamType() { return streamType; }
    public void setStreamType(String streamType) { this.streamType = streamType; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public Long getFileSizeBytes() { return fileSizeBytes; }
    public void setFileSizeBytes(Long fileSizeBytes) { this.fileSizeBytes = fileSizeBytes; }
    public Integer getBufferSizeBytes() { return bufferSizeBytes; }
    public void setBufferSizeBytes(Integer bufferSizeBytes) { this.bufferSizeBytes = bufferSizeBytes; }
    public String getCharsetName() { return charsetName; }
    public void setCharsetName(String charsetName) { this.charsetName = charsetName; }
    public BigDecimal getDurationMs() { return durationMs; }
    public void setDurationMs(BigDecimal durationMs) { this.durationMs = durationMs; }
    public BigDecimal getSpeedMbS() { return speedMbS; }
    public void setSpeedMbS(BigDecimal speedMbS) { this.speedMbS = speedMbS; }
    public Boolean getIntegrityOk() { return integrityOk; }
    public void setIntegrityOk(Boolean integrityOk) { this.integrityOk = integrityOk; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
