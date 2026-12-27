package vn.edu.ltm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import vn.edu.ltm.config.AppProperties;
import vn.edu.ltm.config.NetworkBootstrap;
import vn.edu.ltm.service.HistoryService;

@Controller
public class PageController {

    private final AppProperties props;
    private final NetworkBootstrap net;
    private final HistoryService history;

    public PageController(AppProperties props, NetworkBootstrap net, HistoryService history) {
        this.props = props;
        this.net = net;
        this.history = history;
    }

    private void attachCommon(Model model, String active) {
        model.addAttribute("active", active);
        model.addAttribute("net", props.getNetwork());
        model.addAttribute("tcpBasicUp", net.isTcpBasicRunning());
        model.addAttribute("tcpPoolUp", net.isTcpPoolRunning());
        model.addAttribute("udpUp", net.isUdpRunning());
        model.addAttribute("rmiUp", net.isRmiRunning());
        model.addAttribute("publicHost", props.getPublicHost());
    }

    @GetMapping("/")
    public String index(Model model) {
        attachCommon(model, "home");
        model.addAttribute("summary", history.getSummary());
        model.addAttribute("poolProcessed", net.getTcpPoolProcessed());
        return "index";
    }

    @GetMapping("/lab1")
    public String lab1(Model model) {
        attachCommon(model, "lab1");
        return "lab1-streams";
    }

    @GetMapping("/lab2")
    public String lab2(Model model) {
        attachCommon(model, "lab2");
        model.addAttribute("maxMb", props.getMaxTestFileMb());
        return "lab2-buffered";
    }

    @GetMapping("/lab3")
    public String lab3(Model model) {
        attachCommon(model, "lab3");
        model.addAttribute("logs", net.getTcpPoolLogs());
        return "lab3-threadpool";
    }

    @GetMapping("/lab4")
    public String lab4(Model model) {
        attachCommon(model, "lab4");
        model.addAttribute("logs", net.getTcpBasicLogs());
        return "lab4-tcp-basic";
    }

    @GetMapping("/lab5")
    public String lab5(Model model) {
        attachCommon(model, "lab5");
        model.addAttribute("logs", net.getUdpLogs());
        return "lab5-udp";
    }

    @GetMapping("/lab6")
    public String lab6(Model model) {
        attachCommon(model, "lab6");
        return "lab6-rmi";
    }

    @GetMapping("/history")
    public String history(Model model) {
        attachCommon(model, "history");
        model.addAttribute("sessions", history.getSessions(null));
        return "history";
    }
}
