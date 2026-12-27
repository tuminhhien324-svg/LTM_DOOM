package vn.edu.ltm.network.rmi.server;

import vn.edu.ltm.network.rmi.api.NetworkLabRemote;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Bai 6 - Chay RMI Server doc lap qua rmiregistry.
 */
public class RmiServerMain {

    public static void main(String[] args) throws Exception {
        int registryPort = args.length > 0 ? Integer.parseInt(args[0]) : 1099;
        int exportPort = args.length > 1 ? Integer.parseInt(args[1]) : 1100;
        String serviceName = args.length > 2 ? args[2] : "LabService";
        String hostname = args.length > 3 ? args[3] : "127.0.0.1";

        System.setProperty("java.rmi.server.hostname", hostname);
        Registry registry;
        try {
            registry = LocateRegistry.getRegistry(registryPort);
            registry.list(); // kiem tra rmiregistry da chay chua
            System.out.println("[RMI Server] Ket noi rmiregistry san co o port " + registryPort);
        } catch (Exception ex) {
            registry = LocateRegistry.createRegistry(registryPort);
            System.out.println("[RMI Server] Tu tao rmiregistry noi bo o port " + registryPort);
        }

        NetworkLabRemote impl = new NetworkLabRemoteImpl(exportPort);
        registry.rebind(serviceName, impl);
        System.out.println("[RMI Server] Da bind '" + serviceName + "' (exportPort=" + exportPort + ", host=" + hostname + ")");
        Thread.currentThread().join();
    }
}
