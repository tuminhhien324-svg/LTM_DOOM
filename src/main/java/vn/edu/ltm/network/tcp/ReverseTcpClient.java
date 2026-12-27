package vn.edu.ltm.network.tcp;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class ReverseTcpClient {

    public record Result(String clientId, String request, String threadName,
                         String reversed, double latencyMs, String remoteEndpoint,
                         boolean success, String error) {}

    public static Result send(String host, int port, String clientId, String text) {
        long start = System.nanoTime();
        String endpoint = host + ":" + port;
        try (Socket socket = new Socket(host, port);
             PrintWriter out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
            socket.setSoTimeout(5000);
            out.println(clientId + "|" + text);
            String reply = in.readLine();
            double ms = (System.nanoTime() - start) / 1_000_000.0;
            if (reply == null) {
                return new Result(clientId, text, "", "", ms, endpoint, false, "No response from server");
            }
            int sep = reply.indexOf('|');
            String threadName = sep > 0 ? reply.substring(0, sep) : "unknown";
            String reversed = sep > 0 ? reply.substring(sep + 1) : reply;
            return new Result(clientId, text, threadName, reversed, ms, endpoint, true, null);
        } catch (IOException e) {
            double ms = (System.nanoTime() - start) / 1_000_000.0;
            return new Result(clientId, text, "", "", ms, endpoint, false, e.getMessage());
        }
    }
}
