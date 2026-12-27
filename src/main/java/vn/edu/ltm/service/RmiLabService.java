package vn.edu.ltm.service;

import org.springframework.stereotype.Service;
import vn.edu.ltm.config.AppProperties;
import vn.edu.ltm.entity.DemoSession;
import vn.edu.ltm.entity.RmiTraceLog;
import vn.edu.ltm.network.rmi.api.NetworkLabRemote;
import vn.edu.ltm.network.rmi.client.RmiClientMain;
import vn.edu.ltm.repository.DemoSessionRepository;
import vn.edu.ltm.repository.RmiTraceLogRepository;

import java.util.*;

@Service
public class RmiLabService {

    private final AppProperties props;
    private final DemoSessionRepository sessionRepo;
    private final RmiTraceLogRepository traceRepo;

    public RmiLabService(AppProperties props,
                         DemoSessionRepository sessionRepo,
                         RmiTraceLogRepository traceRepo) {
        this.props = props;
        this.sessionRepo = sessionRepo;
        this.traceRepo = traceRepo;
    }

    public Map<String, Object> invoke(String method, String textArg, Integer a, Integer b, String runBy) throws Exception {
        var net = props.getNetwork();
        String host = "127.0.0.1";
        String m = "addNumbers".equals(method) ? "addNumbers" : "reverseText";
        int va = (a == null) ? 0 : a;
        int vb = (b == null) ? 0 : b;
        String inputDisplay = "addNumbers".equals(m) ? (va + " + " + vb) : (textArg == null ? "" : textArg);

        List<NetworkLabRemote.TraceEvent> traces = RmiClientMain.invokeWithTrace(
                host, net.getRmiRegistryPort(), net.getRmiServiceName(), m, textArg == null ? "" : textArg, va, vb);

        String lastMsg = traces.isEmpty() ? "" : traces.get(traces.size() - 1).message();
        String outputVal = lastMsg.contains("'") ? lastMsg.substring(lastMsg.indexOf('\'') + 1, lastMsg.lastIndexOf('\'')) : lastMsg;

        DemoSession session = sessionRepo.save(new DemoSession(6, "Java RMI (Stub - Skeleton - Server)", runBy, "WEB"));
        for (NetworkLabRemote.TraceEvent ev : traces) {
            RmiTraceLog row = new RmiTraceLog();
            row.setSession(session);
            row.setMethodName(m);
            row.setInputArg(inputDisplay);
            row.setOutputValue(outputVal);
            row.setStepOrder(ev.stepOrder());
            row.setComponent(ev.component());
            row.setMessage(ev.message());
            row.setTimestampNs(ev.timestampNs());
            traceRepo.save(row);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("sessionId", session.getId());
        out.put("registry", host + ":" + net.getRmiRegistryPort() + "/" + net.getRmiServiceName());
        out.put("exportPort", net.getRmiObjectPort());
        out.put("method", m);
        out.put("input", inputDisplay);
        out.put("output", outputVal);
        out.put("traces", traces);
        return out;
    }
}
