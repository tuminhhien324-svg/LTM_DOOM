package vn.edu.ltm.controller;

import org.springframework.web.bind.annotation.*;
import vn.edu.ltm.config.NetworkBootstrap;
import vn.edu.ltm.service.TcpLabService;

import java.util.*;

@RestController
@RequestMapping("/api/tcp")
public class TcpController {

    private final TcpLabService tcpService;
    private final NetworkBootstrap net;

    public TcpController(TcpLabService tcpService, NetworkBootstrap net) {
        this.tcpService = tcpService;
        this.net = net;
    }

    public record BasicRequest(String message, String runBy) {}
    public record BurstRequest(Integer clientCount, List<String> messages, String runBy) {}

    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("basicUp", net.isTcpBasicRunning());
        m.put("poolUp", net.isTcpPoolRunning());
        m.put("poolProcessed", net.getTcpPoolProcessed());
        m.put("basicLogs", net.getTcpBasicLogs());
        m.put("poolLogs", net.getTcpPoolLogs());
        return m;
    }

    @PostMapping("/basic/send")
    public Map<String, Object> sendBasic(@RequestBody BasicRequest req) throws Exception {
        Map<String, Object> out = tcpService.sendBasicOk(req.message(), req.runBy());
        out.put("serverLogs", net.getTcpBasicLogs());
        return out;
    }

    @PostMapping("/pool/burst")
    public Map<String, Object> runBurst(@RequestBody BurstRequest req) throws Exception {
        Map<String, Object> out = tcpService.runParallelBurst(
                req.clientCount() == null ? 3 : req.clientCount(),
                req.messages(),
                req.runBy()
        );
        out.put("serverLogs", net.getTcpPoolLogs());
        return out;
    }
}
