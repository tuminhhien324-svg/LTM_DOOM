package vn.edu.ltm.controller;

import org.springframework.web.bind.annotation.*;
import vn.edu.ltm.service.RmiLabService;

import java.util.Map;

@RestController
@RequestMapping("/api/lab6")
public class RmiController {

    private final RmiLabService rmiService;

    public RmiController(RmiLabService rmiService) {
        this.rmiService = rmiService;
    }

    public record InvokeRequest(String method, String textArg, Integer a, Integer b, String runBy) {}

    @PostMapping("/invoke")
    public Map<String, Object> invoke(@RequestBody InvokeRequest req) throws Exception {
        return rmiService.invoke(req.method(), req.textArg(), req.a(), req.b(), req.runBy());
    }
}
