package vn.edu.ltm.service;

import org.springframework.stereotype.Service;
import vn.edu.ltm.entity.DemoSession;
import vn.edu.ltm.repository.*;

import java.util.*;

@Service
public class HistoryService {

    private final DemoSessionRepository sessionRepo;
    private final IoBenchmarkLogRepository ioRepo;
    private final TcpMessageLogRepository tcpRepo;
    private final UdpPingLogRepository udpRepo;
    private final RmiTraceLogRepository rmiRepo;

    public HistoryService(DemoSessionRepository sessionRepo,
                          IoBenchmarkLogRepository ioRepo,
                          TcpMessageLogRepository tcpRepo,
                          UdpPingLogRepository udpRepo,
                          RmiTraceLogRepository rmiRepo) {
        this.sessionRepo = sessionRepo;
        this.ioRepo = ioRepo;
        this.tcpRepo = tcpRepo;
        this.udpRepo = udpRepo;
        this.rmiRepo = rmiRepo;
    }

    public List<DemoSession> getSessions(Integer topicNo) {
        if (topicNo != null && topicNo >= 1 && topicNo <= 6) {
            return sessionRepo.findTop50ByTopicNoOrderByStartedAtDesc(topicNo);
        }
        return sessionRepo.findTop50ByOrderByStartedAtDesc();
    }

    public Map<Integer, Long> getTopicCounts() {
        Map<Integer, Long> map = new LinkedHashMap<>();
        for (int i = 1; i <= 6; i++) map.put(i, sessionRepo.countByTopicNo(i));
        return map;
    }

    public void deleteSession(Long id) {
        sessionRepo.deleteById(id);
    }

    public String exportSessionsCsv(Integer topicNo) {
        List<DemoSession> list = getSessions(topicNo);
        StringBuilder sb = new StringBuilder("\uFEFFid,topic_no,topic_name,run_by,mode,status,started_at\n");
        for (DemoSession s : list) {
            sb.append(s.getId()).append(",")
              .append(s.getTopicNo()).append(",")
              .append(csv(s.getTopicName())).append(",")
              .append(csv(s.getRunBy())).append(",")
              .append(csv(s.getMode())).append(",")
              .append(csv(s.getStatus())).append(",")
              .append(s.getStartedAt()).append("\n");
        }
        return sb.toString();
    }

    private String csv(String v) {
        if (v == null) return "";
        return "\"" + v.replace("\"", "\"\"") + "\"";
    }

    public Map<String, Object> getSummary() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("sessions", sessionRepo.count());
        m.put("ioLogs", ioRepo.count());
        m.put("tcpLogs", tcpRepo.count());
        m.put("udpLogs", udpRepo.count());
        m.put("rmiLogs", rmiRepo.count());
        m.put("byTopic", getTopicCounts());
        return m;
    }
}
