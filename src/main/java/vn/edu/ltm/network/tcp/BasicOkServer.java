package vn.edu.ltm.network.tcp;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * Bai 4: TCP Socket co ban.
 * Nhan chuoi tu Client -> in ra console -> phan hoi "Received OK".
 * Co the chay nhung trong Spring Boot hoac chay doc lap bang main().
 */
public class BasicOkServer {

    private final int port;
    private final Consumer<String> logger;
    private volatile boolean running;
    private ServerSocket serverSocket;
    private Thread acceptThread;

    public BasicOkServer(int port, Consumer<String> logger) {
        this.port = port;
        this.logger = (logger != null) ? logger : System.out::println;
    }

    public synchronized void start() throws IOException {
        if (running) return;
        serverSocket = new ServerSocket(port);
        running = true;
        acceptThread = new Thread(this::acceptLoop, "tcp-basic-server-" + port);
        acceptThread.setDaemon(true);
        acceptThread.start();
        logger.accept("[TCP Basic Server] Dang lang nghe tren port " + port);
    }

    private void acceptLoop() {
        while (running) {
            try (Socket socket = serverSocket.accept()) {
                handleClient(socket);
            } catch (SocketException se) {
                if (running) logger.accept("[TCP Basic Server] Loi socket: " + se.getMessage());
            } catch (IOException e) {
                if (running) logger.accept("[TCP Basic Server] Loi I/O: " + e.getMessage());
            }
        }
    }

    private void handleClient(Socket socket) throws IOException {
        String remote = socket.getRemoteSocketAddress().toString();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true)) {
            String line;
            while ((line = in.readLine()) != null) {
                if ("EXIT".equalsIgnoreCase(line.trim())) {
                    logger.accept("[TCP Basic Server] Client " + remote + " ngat ket noi.");
                    break;
                }
                logger.accept("[TCP Basic Server] Nhan tu " + remote + ": " + line);
                out.println("Received OK");
            }
        }
    }

    public synchronized void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException ignored) {}
        }
    }

    public boolean isRunning() { return running; }
    public int getPort() { return port; }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        BasicOkServer server = new BasicOkServer(port, System.out::println);
        server.start();
        System.out.println("Nhan Ctrl+C de dung Server.");
        Thread.currentThread().join();
    }
}
