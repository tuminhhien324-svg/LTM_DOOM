package vn.edu.ltm.network.udp;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class UdpPingClient {

    public record PingResult(String payloadSent, String payloadReceived, double rttMs, String status, String error) {}

    public static PingResult sendPing(String host, int port, String payload, int timeoutMs) {
        String msg = (payload == null || payload.isBlank()) ? "Ping" : payload.trim();
        long start = System.nanoTime();
        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setSoTimeout(timeoutMs);
            InetAddress addr = InetAddress.getByName(host);
            byte[] data = msg.getBytes(StandardCharsets.UTF_8);
            DatagramPacket sendPacket = new DatagramPacket(data, data.length, addr, port);
            socket.send(sendPacket);

            byte[] recvBuf = new byte[2048];
            DatagramPacket recvPacket = new DatagramPacket(recvBuf, recvBuf.length);
            socket.receive(recvPacket);
            double rttMs = (System.nanoTime() - start) / 1_000_000.0;
            String received = new String(recvPacket.getData(), recvPacket.getOffset(), recvPacket.getLength(), StandardCharsets.UTF_8);
            return new PingResult(msg, received, rttMs, "OK", null);
        } catch (SocketTimeoutException te) {
            double rttMs = (System.nanoTime() - start) / 1_000_000.0;
            return new PingResult(msg, null, rttMs, "TIMEOUT", "Khong nhan duoc phan hoi sau " + timeoutMs + " ms");
        } catch (IOException e) {
            double rttMs = (System.nanoTime() - start) / 1_000_000.0;
            return new PingResult(msg, null, rttMs, "ERROR", e.getMessage());
        }
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 6000;
        String payload = args.length > 2 ? args[2] : "Ping";
        PingResult res = sendPing(host, port, payload, 3000);
        System.out.printf("UDP %s:%d | Gui: %s | Nhan: %s | RTT: %.3f ms | Status: %s%n",
                host, port, res.payloadSent(), res.payloadReceived(), res.rttMs(), res.status());
        if (res.error() != null) System.out.println("Loi: " + res.error());
    }
}
