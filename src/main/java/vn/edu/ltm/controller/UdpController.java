package vn.edu.ltm.controller;

import org.springframework.web.bind.annotation.*;
import vn.edu.ltm.config.AppProperties;
import vn.edu.ltm.config.NetworkBootstrap;
import vn.edu.ltm.service.UdpLabService;

import java.util.*;

@RestController
@RequestMapping("/api/lab5")
public class UdpController {

    private final UdpLabService udpService;
    private final NetworkBootstrap net;
    private final AppProperties props;

    public UdpController(UdpLabService udpService, NetworkBootstrap net, AppProperties props) {
        this.udpService = udpService;
        this.net = net;
        this.props = props;
    }

    public record PingRequest(String targetIp, Integer port, String payload, String runBy) {}

    @PostMapping("/ping")
    public Map<String, Object> ping(@RequestBody PingRequest req) {
        Map<String, Object> out = udpService.ping(req.targetIp(), req.port(), req.payload(), req.runBy());
        out.put("serverLogs", net.getUdpLogs());
        return out;
    }

    @GetMapping("/netstat")
    public Map<String, Object> netstat(@RequestParam(required = false) Integer port) {
        int p = (port == null || port <= 0) ? props.getNetwork().getUdpPort() : port;
        return Map.of("port", p, "output", udpService.runNetstat(p), "serverLogs", net.getUdpLogs());
    }
}
