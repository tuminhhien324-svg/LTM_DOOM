package vn.edu.ltm.network.udp;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * Bai 5: UDP Server (DatagramSocket / DatagramPacket).
 * Nhan "Ping" -> phan hoi "Pong".
 */
public class UdpPongServer {

    private final int port;
    private final Consumer<String> logger;
    private volatile boolean running;
    private DatagramSocket socket;
    private Thread thread;

    public UdpPongServer(int port, Consumer<String> logger) {
        this.port = port;
        this.logger = (logger != null) ? logger : System.out::println;
    }

    public synchronized void start() throws SocketException {
        if (running) return;
        socket = new DatagramSocket(port);
        running = true;
        thread = new Thread(this::receiveLoop, "udp-pong-server-" + port);
        thread.setDaemon(true);
        thread.start();
        logger.accept("[UDP Pong Server] Dang lang nghe UDP port " + port);
    }

    private void receiveLoop() {
        byte[] buf = new byte[2048];
        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);
                String received = new String(packet.getData(), packet.getOffset(), packet.getLength(), StandardCharsets.UTF_8).trim();
                String reply = "Ping".equalsIgnoreCase(received) ? "Pong" : ("Pong: " + received);
                byte[] outBytes = reply.getBytes(StandardCharsets.UTF_8);
                DatagramPacket outPacket = new DatagramPacket(outBytes, outBytes.length, packet.getAddress(), packet.getPort());
                socket.send(outPacket);
                logger.accept("[UDP Server] " + packet.getAddress().getHostAddress() + ":" + packet.getPort()
                        + " gui '" + received + "' -> tra '" + reply + "'");
            } catch (SocketException se) {
                if (running) logger.accept("[UDP Server] Loi socket: " + se.getMessage());
            } catch (IOException e) {
                if (running) logger.accept("[UDP Server] Loi I/O: " + e.getMessage());
            }
        }
    }

    public synchronized void stop() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    public boolean isRunning() { return running; }
    public int getPort() { return port; }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 6000;
        UdpPongServer server = new UdpPongServer(port, System.out::println);
        server.start();
        System.out.println("Kiem tra port tren Windows: netstat -ano -p udp | findstr :" + port);
        Thread.currentThread().join();
    }
}
