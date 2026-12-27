package vn.edu.ltm.network.rmi.api;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Bai 6 - Phan 1/3: REMOTE INTERFACE
 * Dinh nghia cac phuong thuc cho phep Client goi tu xa qua RMI.
 */
public interface NetworkLabRemote extends Remote {

    record TraceEvent(int stepOrder, String component, String message, long timestampNs) implements java.io.Serializable {}

    record RemoteResult(String methodName, String input, String output, List<TraceEvent> serverTraces) implements java.io.Serializable {}

    RemoteResult reverseText(String input) throws RemoteException;

    RemoteResult addNumbers(int a, int b) throws RemoteException;
}
