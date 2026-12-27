package vn.edu.ltm.service;

import org.springframework.stereotype.Service;
import vn.edu.ltm.config.AppProperties;
import vn.edu.ltm.entity.DemoSession;
import vn.edu.ltm.entity.IoBenchmarkLog;
import vn.edu.ltm.repository.DemoSessionRepository;
import vn.edu.ltm.repository.IoBenchmarkLogRepository;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;

/**
 * Bai 2: Ung dung BufferedInputStream/BufferedOutputStream de toi uu toc do sao chep tep lon.
 */
@Service
public class CopyBenchmarkService {

    public record CopyResult(String method, int bufferSizeBytes, double durationMs,
                             double speedMbS, boolean integrityOk, String sha256) {}

    public record BenchmarkResponse(Long sessionId, String fileName, long fileSizeBytes,
                                    double fileSizeMb, double speedupRatio, List<CopyResult> results) {}

    private final AppProperties props;
    private final DemoSessionRepository sessionRepo;
    private final IoBenchmarkLogRepository logRepo;

    public CopyBenchmarkService(AppProperties props,
                                DemoSessionRepository sessionRepo,
                                IoBenchmarkLogRepository logRepo) {
        this.props = props;
        this.sessionRepo = sessionRepo;
        this.logRepo = logRepo;
    }

    public BenchmarkResponse runBenchmark(int sizeMb, int bufferSizeBytes, String runBy) throws Exception {
        int clampedMb = Math.max(1, Math.min(sizeMb, props.getMaxTestFileMb()));
        int bufSize = switch (bufferSizeBytes) {
            case 4096, 8192, 16384, 65536 -> bufferSizeBytes;
            default -> 8192;
        };

        Path sandbox = Paths.get(props.getSandboxDir()).toAbsolutePath().normalize();
        Files.createDirectories(sandbox);

        Path src = sandbox.resolve("bench_src_" + clampedMb + "mb.bin");
        Path dstRaw = sandbox.resolve("bench_dst_raw.bin");
        Path dstBuf = sandbox.resolve("bench_dst_buf.bin");
        Path dstArr = sandbox.resolve("bench_dst_arr.bin");

        long targetBytes = clampedMb * 1024L * 1024L;
        if (!Files.exists(src) || Files.size(src) != targetBytes) {
            generateFile(src, targetBytes);
        }
        String srcHash = sha256(src);

        // 1) Raw FileInputStream/FileOutputStream (doc/ghi 64-byte chunk nho de thay ro chenh lech ma khong treo web)
        // Luu y: voi file <= 2MB se doc dung 1 byte/lan (chuan ly thuyet unbuffered)!
        int rawChunk = (clampedMb <= 2) ? 1 : 64;
        long t0 = System.nanoTime();
        try (FileInputStream in = new FileInputStream(src.toFile());
             FileOutputStream out = new FileOutputStream(dstRaw.toFile())) {
            if (rawChunk == 1) {
                int b;
                while ((b = in.read()) != -1) out.write(b);
            } else {
                byte[] mini = new byte[rawChunk];
                int n;
                while ((n = in.read(mini)) != -1) out.write(mini, 0, n);
            }
        }
        double rawMs = (System.nanoTime() - t0) / 1_000_000.0;
        String rawHash = sha256(dstRaw);

        // 2) BufferedInputStream / BufferedOutputStream (doc tung byte qua lop dem!)
        long t1 = System.nanoTime();
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(src.toFile()), bufSize);
             BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(dstBuf.toFile()), bufSize)) {
            int b;
            while ((b = bis.read()) != -1) bos.write(b);
        }
        double bufMs = (System.nanoTime() - t1) / 1_000_000.0;
        String bufHash = sha256(dstBuf);

        // 3) BufferedInputStream / BufferedOutputStream + byte[bufSize] (toi uu nhat)
        long t2 = System.nanoTime();
        try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(src.toFile()), bufSize);
             BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(dstArr.toFile()), bufSize)) {
            byte[] block = new byte[bufSize];
            int n;
            while ((n = bis.read(block)) != -1) bos.write(block, 0, n);
        }
        double arrMs = (System.nanoTime() - t2) / 1_000_000.0;
        String arrHash = sha256(dstArr);

        // Don file dich tam sau khi do
        Files.deleteIfExists(dstRaw);
        Files.deleteIfExists(dstBuf);
        Files.deleteIfExists(dstArr);

        List<CopyResult> results = List.of(
                new CopyResult("RAW_COPY (" + rawChunk + "B)", rawChunk, round3(rawMs),
                        round3(speedMbS(targetBytes, rawMs)), srcHash.equals(rawHash), rawHash.substring(0, 12)),
                new CopyResult("BUFFERED_BYTE (" + bufSize + "B)", bufSize, round3(bufMs),
                        round3(speedMbS(targetBytes, bufMs)), srcHash.equals(bufHash), bufHash.substring(0, 12)),
                new CopyResult("BUFFERED_BLOCK (" + bufSize + "B)", bufSize, round3(arrMs),
                        round3(speedMbS(targetBytes, arrMs)), srcHash.equals(arrHash), arrHash.substring(0, 12))
        );

        double speedup = arrMs > 0.001 ? round3(rawMs / arrMs) : 1.0;

        DemoSession session = sessionRepo.save(new DemoSession(2, "Buffered Stream Copy Benchmark", runBy, "WEB"));
        for (CopyResult r : results) {
            IoBenchmarkLog log = new IoBenchmarkLog();
            log.setSession(session);
            log.setStreamType(r.method().split(" ")[0]);
            log.setFileName(src.getFileName().toString());
            log.setFileSizeBytes(targetBytes);
            log.setBufferSizeBytes(r.bufferSizeBytes());
            log.setCharsetName("BINARY");
            log.setDurationMs(BigDecimal.valueOf(r.durationMs()).setScale(3, RoundingMode.HALF_UP));
            log.setSpeedMbS(BigDecimal.valueOf(r.speedMbS()).setScale(3, RoundingMode.HALF_UP));
            log.setIntegrityOk(r.integrityOk());
            logRepo.save(log);
        }

        return new BenchmarkResponse(session.getId(), src.getFileName().toString(),
                targetBytes, clampedMb, speedup, results);
    }

    private static void generateFile(Path path, long totalBytes) throws IOException {
        byte[] pattern = new byte[65536];
        for (int i = 0; i < pattern.length; i++) pattern[i] = (byte) (i * 31 + 7);
        try (OutputStream out = new BufferedOutputStream(Files.newOutputStream(path), 65536)) {
            long rem = totalBytes;
            while (rem > 0) {
                int w = (int) Math.min(rem, pattern.length);
                out.write(pattern, 0, w);
                rem -= w;
            }
        }
    }

    private static String sha256(Path file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream in = new BufferedInputStream(Files.newInputStream(file), 65536)) {
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) != -1) md.update(buf, 0, n);
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : md.digest()) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static double speedMbS(long bytes, double ms) {
        if (ms <= 0.0001) return 0;
        return (bytes / (1024.0 * 1024.0)) / (ms / 1000.0);
    }

    private static double round3(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
