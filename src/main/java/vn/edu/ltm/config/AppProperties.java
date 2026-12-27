package vn.edu.ltm.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String sandboxDir = "./data/sandbox";
    private int maxTestFileMb = 30;
    private String publicHost = "localhost";
    private Network network = new Network();

    public String getSandboxDir() { return sandboxDir; }
    public void setSandboxDir(String sandboxDir) { this.sandboxDir = sandboxDir; }
    public int getMaxTestFileMb() { return maxTestFileMb; }
    public void setMaxTestFileMb(int maxTestFileMb) { this.maxTestFileMb = maxTestFileMb; }
    public String getPublicHost() { return publicHost; }
    public void setPublicHost(String publicHost) { this.publicHost = publicHost; }
    public Network getNetwork() { return network; }
    public void setNetwork(Network network) { this.network = network; }

    public static class Network {
        private boolean autoStart = true;
        private int tcpBasicPort = 5000;
        private int tcpPoolPort = 5001;
        private int tcpPoolSize = 5;
        private int udpPort = 6000;
        private int rmiRegistryPort = 1099;
        private int rmiObjectPort = 1100;
        private String rmiServiceName = "LabService";
        private String rmiHostname = "127.0.0.1";

        public boolean isAutoStart() { return autoStart; }
        public void setAutoStart(boolean autoStart) { this.autoStart = autoStart; }
        public int getTcpBasicPort() { return tcpBasicPort; }
        public void setTcpBasicPort(int tcpBasicPort) { this.tcpBasicPort = tcpBasicPort; }
        public int getTcpPoolPort() { return tcpPoolPort; }
        public void setTcpPoolPort(int tcpPoolPort) { this.tcpPoolPort = tcpPoolPort; }
        public int getTcpPoolSize() { return tcpPoolSize; }
        public void setTcpPoolSize(int tcpPoolSize) { this.tcpPoolSize = tcpPoolSize; }
        public int getUdpPort() { return udpPort; }
        public void setUdpPort(int udpPort) { this.udpPort = udpPort; }
        public int getRmiRegistryPort() { return rmiRegistryPort; }
        public void setRmiRegistryPort(int rmiRegistryPort) { this.rmiRegistryPort = rmiRegistryPort; }
        public int getRmiObjectPort() { return rmiObjectPort; }
        public void setRmiObjectPort(int rmiObjectPort) { this.rmiObjectPort = rmiObjectPort; }
        public String getRmiServiceName() { return rmiServiceName; }
        public void setRmiServiceName(String rmiServiceName) { this.rmiServiceName = rmiServiceName; }
        public String getRmiHostname() { return rmiHostname; }
        public void setRmiHostname(String rmiHostname) { this.rmiHostname = rmiHostname; }
    }
}
