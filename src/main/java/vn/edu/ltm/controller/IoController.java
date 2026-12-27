package vn.edu.ltm.controller;

import org.springframework.web.bind.annotation.*;
import vn.edu.ltm.service.CopyBenchmarkService;
import vn.edu.ltm.service.StreamBenchmarkService;

@RestController
@RequestMapping("/api")
public class IoController {

    private final StreamBenchmarkService streamService;
    private final CopyBenchmarkService copyService;

    public IoController(StreamBenchmarkService streamService, CopyBenchmarkService copyService) {
        this.streamService = streamService;
        this.copyService = copyService;
    }

    public record Lab1Request(String fileName, String content, Integer repeatCount, Integer iterations, String runBy) {}
    public record Lab2Request(Integer sizeMb, Integer bufferSize, String runBy) {}

    @PostMapping("/lab1/compare")
    public StreamBenchmarkService.CompareResponse compare(@RequestBody Lab1Request req) throws Exception {
        return streamService.compare(
                req.fileName(),
                req.content(),
                req.repeatCount() == null ? 2000 : req.repeatCount(),
                req.iterations() == null ? 5 : req.iterations(),
                req.runBy()
        );
    }

    @PostMapping("/lab2/benchmark")
    public CopyBenchmarkService.BenchmarkResponse benchmark(@RequestBody Lab2Request req) throws Exception {
        return copyService.runBenchmark(
                req.sizeMb() == null ? 2 : req.sizeMb(),
                req.bufferSize() == null ? 8192 : req.bufferSize(),
                req.runBy()
        );
    }
}
