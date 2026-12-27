package vn.edu.ltm.network.rmi.client;

import vn.edu.ltm.network.rmi.api.NetworkLabRemote;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Bai 6 - Phan 3/3: RMI CLIENT
 * Tra cuu Stub tu rmiregistry va goi ham tu xa, ghi lai thu tu Stub -> Skeleton -> Server.
 */
public class RmiClientMain {

    public static List<NetworkLabRemote.TraceEvent> invokeWithTrace(
            String host, int registryPort, String serviceName,
            String method, String textArg, int a, int b) throws Exception {

        List<NetworkLabRemote.TraceEvent> all = new ArrayList<>();
        all.add(new NetworkLabRemote.TraceEvent(1, "CLIENT",
                "Client bat dau goi ham tu xa '" + method + "'", System.nanoTime()));

        Registry registry = LocateRegistry.getRegistry(host, registryPort);
        NetworkLabRemote stub = (NetworkLabRemote) registry.lookup(serviceName);
        all.add(new NetworkLabRemote.TraceEvent(2, "REGISTRY",
                "Lookup '" + serviceName + "' tai rmiregistry " + host + ":" + registryPort + " thanh cong",
                System.nanoTime()));

        all.add(new NetworkLabRemote.TraceEvent(3, "STUB",
                "Stub (" + stub.getClass().getSimpleName() + ") dong goi (marshal) tham so va gui qua TCP",
                System.nanoTime()));

        NetworkLabRemote.RemoteResult res = "addNumbers".equals(method)
                ? stub.addNumbers(a, b)
                : stub.reverseText(textArg);

        all.addAll(res.serverTraces());
        all.add(new NetworkLabRemote.TraceEvent(6, "STUB",
                "Stub nhan phan hoi va giai ma (unmarshal) ket qua: '" + res.output() + "'",
                System.nanoTime()));
        all.add(new NetworkLabRemote.TraceEvent(7, "CLIENT",
                "Client nhan ket qua cuoi cung: '" + res.output() + "'",
                System.nanoTime()));

        all.sort(Comparator.comparingInt(NetworkLabRemote.TraceEvent::stepOrder));
        return all;
    }

    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 1099;
        String service = args.length > 2 ? args[2] : "LabService";
        String input = args.length > 3 ? args[3] : "Lap Trinh Mang RMI";

        List<NetworkLabRemote.TraceEvent> traces = invokeWithTrace(host, port, service, "reverseText", input, 0, 0);
        for (NetworkLabRemote.TraceEvent ev : traces) {
            System.out.printf("Buoc %d [%-8s] %s%n", ev.stepOrder(), ev.component(), ev.message());
        }
    }
}
