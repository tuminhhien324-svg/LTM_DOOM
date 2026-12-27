package vn.edu.ltm.config;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import vn.edu.ltm.network.rmi.api.NetworkLabRemote;
import vn.edu.ltm.network.rmi.server.NetworkLabRemoteImpl;
import vn.edu.ltm.network.tcp.BasicOkServer;
import vn.edu.ltm.network.tcp.ReverseThreadPoolServer;
import vn.edu.ltm.network.udp.UdpPongServer;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Tu dong khoi dong cac Server mang nhung (TCP 5000, TCP Pool 5001, UDP 6000, RMI 1099/1100)
 * ben trong cung 1 project Spring Boot.
 */
@Component
public class NetworkBootstrap {

    private static final Logger log = LoggerFactory.getLogger(NetworkBootstrap.class);
    private static final int MAX_LOG_LINES = 60;

    private final AppProperties props;
    private BasicOkServer basicServer;
    private ReverseThreadPoolServer poolServer;
    private UdpPongServer udpServer;
    private Registry rmiRegistry;
    private NetworkLabRemote rmiImpl;
    private boolean rmiBound;

    private final Deque<String> tcpBasicLogs = new ConcurrentLinkedDeque<>();
    private final Deque<String> tcpPoolLogs = new ConcurrentLinkedDeque<>();
    private final Deque<String> udpLogs = new ConcurrentLinkedDeque<>();

    public NetworkBootstrap(AppProperties props) {
        this.props = props;
    }

    private void pushLog(Deque<String> deque, String line) {
        log.info(line);
        deque.addFirst(line);
        while (deque.size() > MAX_LOG_LINES) deque.removeLast();
    }

    @PostConstruct
    public void startAll() {
        var net = props.getNetwork();
        if (!net.isAutoStart()) {
            log.info("NETWORK_AUTO_START=false -> Bo qua khoi dong server mang noi bo.");
            return;
        }
        try {
            basicServer = new BasicOkServer(net.getTcpBasicPort(), s -> pushLog(tcpBasicLogs, s));
            basicServer.start();
        } catch (Exception e) {
            pushLog(tcpBasicLogs, "[TCP Basic] Khong the start port " + net.getTcpBasicPort() + ": " + e.getMessage());
        }
        try {
            poolServer = new ReverseThreadPoolServer(net.getTcpPoolPort(), net.getTcpPoolSize(), s -> pushLog(tcpPoolLogs, s));
            poolServer.start();
        } catch (Exception e) {
            pushLog(tcpPoolLogs, "[TCP Pool] Khong the start port " + net.getTcpPoolPort() + ": " + e.getMessage());
        }
        try {
            udpServer = new UdpPongServer(net.getUdpPort(), s -> pushLog(udpLogs, s));
            udpServer.start();
        } catch (Exception e) {
            pushLog(udpLogs, "[UDP] Khong the start port " + net.getUdpPort() + ": " + e.getMessage());
        }
        try {
            System.setProperty("java.rmi.server.hostname", net.getRmiHostname());
            try {
                Registry existing = LocateRegistry.getRegistry(net.getRmiRegistryPort());
                existing.list();
                rmiRegistry = existing;
            } catch (Exception ex) {
                rmiRegistry = LocateRegistry.createRegistry(net.getRmiRegistryPort());
            }
            rmiImpl = new NetworkLabRemoteImpl(net.getRmiObjectPort());
            rmiRegistry.rebind(net.getRmiServiceName(), rmiImpl);
            rmiBound = true;
            log.info("[RMI] Bound '{}' tai port {} (exportPort={}, host={})",
                    net.getRmiServiceName(), net.getRmiRegistryPort(), net.getRmiObjectPort(), net.getRmiHostname());
        } catch (Exception e) {
            log.warn("[RMI] Khong the khoi dong RMI: {}", e.getMessage());
        }
    }

    @PreDestroy
    public void stopAll() {
        if (basicServer != null) basicServer.stop();
        if (poolServer != null) poolServer.stop();
        if (udpServer != null) udpServer.stop();
        if (rmiImpl != null) {
            try { UnicastRemoteObject.unexportObject(rmiImpl, true); } catch (Exception ignored) {}
        }
    }

    public boolean isTcpBasicRunning() { return basicServer != null && basicServer.isRunning(); }
    public boolean isTcpPoolRunning() { return poolServer != null && poolServer.isRunning(); }
    public int getTcpPoolProcessed() { return poolServer != null ? poolServer.getProcessedCount() : 0; }
    public boolean isUdpRunning() { return udpServer != null && udpServer.isRunning(); }
    public boolean isRmiRunning() { return rmiBound; }
    public List<String> getTcpBasicLogs() { return List.copyOf(tcpBasicLogs); }
    public List<String> getTcpPoolLogs() { return List.copyOf(tcpPoolLogs); }
    public List<String> getUdpLogs() { return List.copyOf(udpLogs); }
}
