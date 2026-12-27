package vn.edu.ltm.service;

import org.springframework.stereotype.Service;
import vn.edu.ltm.config.AppProperties;
import vn.edu.ltm.entity.DemoSession;
import vn.edu.ltm.entity.TcpMessageLog;
import vn.edu.ltm.network.tcp.BasicOkClient;
import vn.edu.ltm.network.tcp.ReverseTcpClient;
import vn.edu.ltm.repository.DemoSessionRepository;
import vn.edu.ltm.repository.TcpMessageLogRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.*;

@Service
public class TcpLabService {

    private final AppProperties props;
    private final DemoSessionRepository sessionRepo;
    private final TcpMessageLogRepository msgRepo;

    public TcpLabService(AppProperties props,
                         DemoSessionRepository sessionRepo,
                         TcpMessageLogRepository msgRepo) {
        this.props = props;
        this.sessionRepo = sessionRepo;
        this.msgRepo = msgRepo;
    }

    // Bai 4: Gui chuoi toi TCP Basic Server -> nhan "Received OK"
    public Map<String, Object> sendBasicOk(String message, String runBy) throws IOException {
        String host = "127.0.0.1";
        int port = props.getNetwork().getTcpBasicPort();
        String msg = (message == null || message.isBlank()) ? "Hello TCP Socket" : message.trim();

        BasicOkClient.Response res = BasicOkClient.sendOnce(host, port, msg);

        DemoSession session = sessionRepo.save(new DemoSession(4, "TCP Socket co ban (Received OK)", runBy, "WEB"));
        TcpMessageLog row = new TcpMessageLog();
        row.setSession(session);
        row.setServerMode("BASIC_OK");
        row.setClientId("WebClient");
        row.setThreadName("tcp-basic-server-" + port);
        row.setRemoteEndpoint(res.remoteEndpoint());
        row.setRequestText(msg);
        row.setResponseText(res.response());
        row.setLatencyMs(BigDecimal.valueOf(res.latencyMs()).setScale(3, RoundingMode.HALF_UP));
        msgRepo.save(row);

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sessionId", session.getId());
        out.put("endpoint", res.remoteEndpoint());
        out.put("sent", msg);
        out.put("received", res.response());
        out.put("latencyMs", Math.round(res.latencyMs() * 1000.0) / 1000.0);
        return out;
    }

    // Bai 3: Chay song song >= 3 TCP client toi ThreadPool Server
    public Map<String, Object> runParallelBurst(int clientCount, List<String> messages, String runBy) throws InterruptedException {
        int count = Math.max(3, Math.min(clientCount, 20));
        String host = "127.0.0.1";
        int port = props.getNetwork().getTcpPoolPort();

        ExecutorService launcher = Executors.newFixedThreadPool(count);
        CountDownLatch ready = new CountDownLatch(count);
        CountDownLatch startGun = new CountDownLatch(1);
        List<Future<ReverseTcpClient.Result>> futures = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            final int idx = i + 1;
            final String text = (messages != null && i < messages.size() && messages.get(i) != null && !messages.get(i).isBlank())
                    ? messages.get(i).trim()
                    : "Xin chao tu Client #" + idx;
            futures.add(launcher.submit(() -> {
                ready.countDown();
                startGun.await(3, TimeUnit.SECONDS);
                return ReverseTcpClient.send(host, port, "Client-" + idx, text);
            }));
        }
        ready.await(3, TimeUnit.SECONDS);
        startGun.countDown();

        List<ReverseTcpClient.Result> results = new ArrayList<>();
        for (Future<ReverseTcpClient.Result> f : futures) {
            try {
                results.add(f.get(10, TimeUnit.SECONDS));
            } catch (Exception e) {
                results.add(new ReverseTcpClient.Result("Client", "", "", "", 0, host + ":" + port, false, e.getMessage()));
            }
        }
        launcher.shutdownNow();

        DemoSession session = sessionRepo.save(new DemoSession(3, "TCP Server da luong (ThreadPool)", runBy, "WEB"));
        for (ReverseTcpClient.Result r : results) {
            TcpMessageLog row = new TcpMessageLog();
            row.setSession(session);
            row.setServerMode("THREAD_POOL");
            row.setClientId(r.clientId());
            row.setThreadName(r.threadName());
            row.setRemoteEndpoint(r.remoteEndpoint());
            row.setRequestText(r.request());
            row.setResponseText(r.success() ? r.reversed() : ("ERROR: " + r.error()));
            row.setLatencyMs(BigDecimal.valueOf(r.latencyMs()).setScale(3, RoundingMode.HALF_UP));
            msgRepo.save(row);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sessionId", session.getId());
        out.put("port", port);
        out.put("clientCount", count);
        out.put("results", results);
        return out;
    }
}
