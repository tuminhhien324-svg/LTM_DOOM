package vn.edu.ltm;

import org.junit.jupiter.api.Test;
import vn.edu.ltm.network.rmi.api.NetworkLabRemote;
import vn.edu.ltm.network.rmi.client.RmiClientMain;
import vn.edu.ltm.network.rmi.server.NetworkLabRemoteImpl;
import vn.edu.ltm.network.tcp.BasicOkClient;
import vn.edu.ltm.network.tcp.BasicOkServer;
import vn.edu.ltm.network.tcp.ReverseTcpClient;
import vn.edu.ltm.network.tcp.ReverseThreadPoolServer;
import vn.edu.ltm.network.udp.UdpPingClient;
import vn.edu.ltm.network.udp.UdpPongServer;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class CoreLabTests {

    @Test
    void tcpBasicReturnsReceivedOk() throws Exception {
        BasicOkServer server = new BasicOkServer(15000, s -> {});
        server.start();
        try {
            var res = BasicOkClient.sendOnce("127.0.0.1", 15000, "Hello TCP");
            assertEquals("Received OK", res.response());
        } finally {
            server.stop();
        }
    }

    @Test
    void tcpThreadPoolHandlesThreeClientsInParallel() throws Exception {
        ReverseThreadPoolServer server = new ReverseThreadPoolServer(15001, 4, s -> {});
        server.start();
        ExecutorService exec = Executors.newFixedThreadPool(3);
        try {
            List<Future<ReverseTcpClient.Result>> futures = List.of(
                    exec.submit(() -> ReverseTcpClient.send("127.0.0.1", 15001, "C1", "abc")),
                    exec.submit(() -> ReverseTcpClient.send("127.0.0.1", 15001, "C2", "hello")),
                    exec.submit(() -> ReverseTcpClient.send("127.0.0.1", 15001, "C3", "12345"))
            );
            assertEquals("cba", futures.get(0).get(5, TimeUnit.SECONDS).reversed());
            assertEquals("olleh", futures.get(1).get(5, TimeUnit.SECONDS).reversed());
            assertEquals("54321", futures.get(2).get(5, TimeUnit.SECONDS).reversed());
        } finally {
            exec.shutdownNow();
            server.stop();
        }
    }

    @Test
    void udpPingReturnsPong() throws Exception {
        UdpPongServer server = new UdpPongServer(16000, s -> {});
        server.start();
        try {
            var res = UdpPingClient.sendPing("127.0.0.1", 16000, "Ping", 2000);
            assertEquals("OK", res.status());
            assertEquals("Pong", res.payloadReceived());
        } finally {
            server.stop();
        }
    }

    @Test
    void rmiTracesStubSkeletonServerOrder() throws Exception {
        Registry reg = LocateRegistry.createRegistry(11099);
        NetworkLabRemote impl = new NetworkLabRemoteImpl(11100);
        reg.rebind("TestLabService", impl);
        try {
            var traces = RmiClientMain.invokeWithTrace("127.0.0.1", 11099, "TestLabService", "reverseText", "Java", 0, 0);
            assertEquals(7, traces.size());
            assertEquals("CLIENT", traces.get(0).component());
            assertEquals("REGISTRY", traces.get(1).component());
            assertEquals("STUB", traces.get(2).component());
            assertEquals("SKELETON", traces.get(3).component());
            assertEquals("SERVER", traces.get(4).component());
            assertTrue(traces.get(6).message().contains("avaJ"));
        } finally {
            UnicastRemoteObject.unexportObject(impl, true);
            UnicastRemoteObject.unexportObject(reg, true);
        }
    }
}
