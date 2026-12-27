package vn.edu.ltm.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "RMI_TRACE_LOGS")
public class RmiTraceLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private DemoSession session;

    @Column(name = "method_name", nullable = false, length = 100)
    private String methodName;

    @Column(name = "input_arg", length = 500)
    private String inputArg;

    @Column(name = "output_value", length = 500)
    private String outputValue;

    @Column(name = "step_order", nullable = false)
    private Integer stepOrder;

    @Column(name = "component", nullable = false, length = 30)
    private String component;

    @Column(name = "message", nullable = false, length = 500)
    private String message;

    @Column(name = "timestamp_ns", nullable = false)
    private Long timestampNs;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public DemoSession getSession() { return session; }
    public void setSession(DemoSession session) { this.session = session; }
    public String getMethodName() { return methodName; }
    public void setMethodName(String methodName) { this.methodName = methodName; }
    public String getInputArg() { return inputArg; }
    public void setInputArg(String inputArg) { this.inputArg = inputArg; }
    public String getOutputValue() { return outputValue; }
    public void setOutputValue(String outputValue) { this.outputValue = outputValue; }
    public Integer getStepOrder() { return stepOrder; }
    public void setStepOrder(Integer stepOrder) { this.stepOrder = stepOrder; }
    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Long getTimestampNs() { return timestampNs; }
    public void setTimestampNs(Long timestampNs) { this.timestampNs = timestampNs; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
