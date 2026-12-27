package vn.edu.ltm.network.tcp;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Bai 4: TCP Socket Client co ban.
 * Chay duoc doc lap qua console (2 cua so console) hoac goi ham sendOnce() tu Web UI.
 */
public class BasicOkClient {

    public record Response(String response, double latencyMs, String remoteEndpoint) {}

    public static Response sendOnce(String host, int port, String message) throws IOException {
        long start = System.nanoTime();
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            socket.setSoTimeout(5000);
            out.println(message);
            String reply = in.readLine();
            double ms = (System.nanoTime() - start) / 1_000_000.0;
            return new Response(reply == null ? "" : reply, ms, host + ":" + port);
        }
    }

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 5000;
        System.out.println("[TCP Basic Client] Ket noi toi " + host + ":" + port);
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             Scanner sc = new Scanner(System.in, StandardCharsets.UTF_8)) {
            System.out.println("Nhap chuoi de gui (go EXIT de thoat):");
            while (true) {
                System.out.print("> ");
                if (!sc.hasNextLine()) break;
                String msg = sc.nextLine();
                out.println(msg);
                if ("EXIT".equalsIgnoreCase(msg.trim())) break;
                String reply = in.readLine();
                System.out.println("Server tra ve: " + reply);
            }
        }
    }
}
