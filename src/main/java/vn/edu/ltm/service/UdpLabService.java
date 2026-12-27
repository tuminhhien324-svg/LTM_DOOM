package vn.edu.ltm.service;

import org.springframework.stereotype.Service;
import vn.edu.ltm.config.AppProperties;
import vn.edu.ltm.entity.DemoSession;
import vn.edu.ltm.entity.UdpPingLog;
import vn.edu.ltm.network.udp.UdpPingClient;
import vn.edu.ltm.repository.DemoSessionRepository;
import vn.edu.ltm.repository.UdpPingLogRepository;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class UdpLabService {

    private final AppProperties props;
    private final DemoSessionRepository sessionRepo;
    private final UdpPingLogRepository udpRepo;

    public UdpLabService(AppProperties props,
                         DemoSessionRepository sessionRepo,
                         UdpPingLogRepository udpRepo) {
        this.props = props;
        this.sessionRepo = sessionRepo;
        this.udpRepo = udpRepo;
    }

    public Map<String, Object> ping(String targetIp, Integer port, String payload, String runBy) {
        String host = (targetIp == null || targetIp.isBlank()) ? "127.0.0.1" : targetIp.trim();
        int targetPort = (port == null || port <= 0) ? props.getNetwork().getUdpPort() : port;
        String msg = (payload == null || payload.isBlank()) ? "Ping" : payload.trim();

        UdpPingClient.PingResult res = UdpPingClient.sendPing(host, targetPort, msg, 3000);
        String netstat = runNetstat(props.getNetwork().getUdpPort());

        DemoSession session = sessionRepo.save(new DemoSession(5, "UDP Ping/Pong & netstat", runBy, "WEB"));
        UdpPingLog row = new UdpPingLog();
        row.setSession(session);
        row.setTargetIp(host);
        row.setTargetPort(targetPort);
        row.setPayloadSent(res.payloadSent());
        row.setPayloadReceived(res.payloadReceived());
        row.setRttMs(BigDecimal.valueOf(res.rttMs()).setScale(3, RoundingMode.HALF_UP));
        row.setStatus(res.status());
        row.setNetstatSnapshot(netstat.length() > 4000 ? netstat.substring(0, 4000) : netstat);
        udpRepo.save(row);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sessionId", session.getId());
        out.put("targetIp", host);
        out.put("targetPort", targetPort);
        out.put("payloadSent", res.payloadSent());
        out.put("payloadReceived", res.payloadReceived());
        out.put("rttMs", Math.round(res.rttMs() * 1000.0) / 1000.0);
        out.put("status", res.status());
        out.put("error", res.error());
        out.put("netstat", netstat);
        return out;
    }

    public String runNetstat(int port) {
        boolean isWin = System.getProperty("os.name", "").toLowerCase().contains("win");
        List<String> cmd = isWin
                ? List.of("cmd", "/c", "netstat -ano -p udp | findstr :" + port)
                : List.of("sh", "-c", "(ss -ulnp 2>/dev/null || netstat -ulnp 2>/dev/null) | grep :" + port + " || echo 'No listener found on UDP :" + port + "'");
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append("\n");
            }
            p.waitFor();
            String out = sb.toString().trim();
            return out.isEmpty() ? ("Khong tim thay dong UDP port :" + port) : out;
        } catch (Exception e) {
            return "Khong the chay netstat: " + e.getMessage();
        }
    }
}
