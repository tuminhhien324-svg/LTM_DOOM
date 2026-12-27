package vn.edu.ltm.network.tcp;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Bai 3: Server TCP da luong dung ThreadPool (ExecutorService).
 * Nhan "<clientId>|<text>" -> tra "<threadName>|<reversedText>".
 */
public class ReverseThreadPoolServer {

    private final int port;
    private final int poolSize;
    private final Consumer<String> logger;
    private final AtomicInteger processedCount = new AtomicInteger(0);
    private volatile boolean running;
    private ServerSocket serverSocket;
    private ExecutorService pool;
    private Thread acceptThread;

    public ReverseThreadPoolServer(int port, int poolSize, Consumer<String> logger) {
        this.port = port;
        this.poolSize = Math.max(1, poolSize);
        this.logger = (logger != null) ? logger : System.out::println;
    }

    public synchronized void start() throws IOException {
        if (running) return;
        serverSocket = new ServerSocket(port);
        AtomicInteger threadIdx = new AtomicInteger(1);
        pool = Executors.newFixedThreadPool(poolSize, r -> {
            Thread t = new Thread(r, "pool-worker-" + threadIdx.getAndIncrement());
            t.setDaemon(true);
            return t;
        });
        running = true;
        acceptThread = new Thread(this::acceptLoop, "tcp-pool-acceptor-" + port);
        acceptThread.setDaemon(true);
        acceptThread.start();
        logger.accept("[TCP ThreadPool Server] Lang nghe port " + port + " (poolSize=" + poolSize + ")");
    }

    private void acceptLoop() {
        while (running) {
            try {
                Socket client = serverSocket.accept();
                pool.submit(() -> handleClient(client));
            } catch (SocketException se) {
                if (running) logger.accept("[TCP ThreadPool Server] Loi socket: " + se.getMessage());
            } catch (IOException e) {
                if (running) logger.accept("[TCP ThreadPool Server] Loi I/O: " + e.getMessage());
            }
        }
    }

    private void handleClient(Socket socket) {
        String threadName = Thread.currentThread().getName();
        try (Socket s = socket;
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {
            s.setSoTimeout(10_000);
            String line;
            while ((line = in.readLine()) != null) {
                if ("EXIT".equalsIgnoreCase(line.trim())) break;
                int sep = line.indexOf('|');
                String clientId = sep > 0 ? line.substring(0, sep) : "Client";
                String payload = sep > 0 ? line.substring(sep + 1) : line;
                String reversed = new StringBuilder(payload).reverse().toString();
                processedCount.incrementAndGet();
                logger.accept("[" + threadName + "] " + clientId + " -> '" + payload + "' => '" + reversed + "'");
                out.println(threadName + "|" + reversed);
            }
        } catch (IOException e) {
            if (running) logger.accept("[" + threadName + "] Client dong ket noi: " + e.getMessage());
        }
    }

    public synchronized void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try { serverSocket.close(); } catch (IOException ignored) {}
        }
        if (pool != null) pool.shutdownNow();
    }

    public boolean isRunning() { return running; }
    public int getPort() { return port; }
    public int getPoolSize() { return poolSize; }
    public int getProcessedCount() { return processedCount.get(); }

    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5001;
        int poolSize = args.length > 1 ? Integer.parseInt(args[1]) : 5;
        ReverseThreadPoolServer server = new ReverseThreadPoolServer(port, poolSize, System.out::println);
        server.start();
        System.out.println("Nhan Ctrl+C de dung ThreadPool Server.");
        Thread.currentThread().join();
    }
}
