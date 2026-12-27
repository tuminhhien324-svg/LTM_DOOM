package vn.edu.ltm.network.rmi.server;

import vn.edu.ltm.network.rmi.api.NetworkLabRemote;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

/**
 * Bai 6 - Phan 2/3: REMOTE OBJECT IMPLEMENTATION (Server)
 * Xuat doi tuong tren exportPort co dinh de de mo Firewall khi deploy Internet.
 *
 * Luu y JDK 15+ (may nay JDK 23): rmic da bi loai bo.
 * Stub duoc tao tu dong bang Dynamic Proxy; Skeleton duoc xu ly ben trong JVM (UnicastServerRef).
 */
public class NetworkLabRemoteImpl extends UnicastRemoteObject implements NetworkLabRemote {

    public NetworkLabRemoteImpl(int exportPort) throws RemoteException {
        super(exportPort);
    }

    @Override
    public RemoteResult reverseText(String input) throws RemoteException {
        List<TraceEvent> traces = new ArrayList<>();
        traces.add(new TraceEvent(4, "SKELETON",
                "Skeleton (JVM UnicastServerRef) nhan goi tin va giai ma tham so (unmarshal): '" + input + "'",
                System.nanoTime()));
        String safe = (input == null) ? "" : input;
        String reversed = new StringBuilder(safe).reverse().toString();
        traces.add(new TraceEvent(5, "SERVER",
                "Server thuc thi reverseText() tren thread " + Thread.currentThread().getName() + " -> '" + reversed + "'",
                System.nanoTime()));
        return new RemoteResult("reverseText", safe, reversed, traces);
    }

    @Override
    public RemoteResult addNumbers(int a, int b) throws RemoteException {
        List<TraceEvent> traces = new ArrayList<>();
        traces.add(new TraceEvent(4, "SKELETON",
                "Skeleton (JVM UnicastServerRef) nhan goi tin va giai ma tham so: a=" + a + ", b=" + b,
                System.nanoTime()));
        int sum = a + b;
        traces.add(new TraceEvent(5, "SERVER",
                "Server thuc thi addNumbers() -> " + sum,
                System.nanoTime()));
        return new RemoteResult("addNumbers", a + " + " + b, String.valueOf(sum), traces);
    }
}
