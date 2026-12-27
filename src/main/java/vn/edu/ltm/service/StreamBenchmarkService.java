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
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Bai 1: So sanh luong byte (FileInputStream) va luong ky tu (FileReader).
 * Co ghi/doc file .txt UTF-8 trong thu muc sandbox an toan.
 */
@Service
public class StreamBenchmarkService {

    public record StreamResult(String streamType, long sizeBytes, long unitsRead,
                               double durationMs, double speedMbS, String preview,
                               String note, boolean vietnameseIntact) {}

    public record CompareResponse(Long sessionId, String fileName, long fileSizeBytes,
                                  int iterations, List<StreamResult> results) {}

    private final AppProperties props;
    private final DemoSessionRepository sessionRepo;
    private final IoBenchmarkLogRepository logRepo;

    public StreamBenchmarkService(AppProperties props,
                                  DemoSessionRepository sessionRepo,
                                  IoBenchmarkLogRepository logRepo) {
        this.props = props;
        this.sessionRepo = sessionRepo;
        this.logRepo = logRepo;
    }

    private Path sandboxDir() throws IOException {
        Path dir = Paths.get(props.getSandboxDir()).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        return dir;
    }

    private Path safeFile(String name) throws IOException {
        String clean = (name == null || name.isBlank()) ? "sample_b1.txt" : name.trim();
        clean = clean.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (!clean.endsWith(".txt")) clean += ".txt";
        Path p = sandboxDir().resolve(clean).normalize();
        if (!p.startsWith(sandboxDir())) throw new IllegalArgumentException("Ten file khong hop le");
        return p;
    }

    public Path writeSampleFile(String fileName, String content, int repeatCount) throws IOException {
        Path file = safeFile(fileName);
        int repeat = Math.max(1, Math.min(repeatCount, 50000));
        String base = (content == null || content.isBlank())
                ? "Xin chào Lập Trình Mạng Java - So sánh FileInputStream và FileReader (UTF-8 tiếng Việt).\n"
                : content + (content.endsWith("\n") ? "" : "\n");
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (int i = 0; i < repeat; i++) {
                writer.write(base);
            }
        }
        return file;
    }

    public CompareResponse compare(String fileName, String content, int repeatCount, int iterations, String runBy) throws IOException {
        int iter = Math.max(1, Math.min(iterations, 20));
        Path file = writeSampleFile(fileName, content, repeatCount);
        long size = Files.size(file);

        // 1) FileInputStream - doc mang byte (nhi phan) roi decode UTF-8
        long byteTotal = 0;
        String bytePreview = "";
        long t0 = System.nanoTime();
        for (int i = 0; i < iter; i++) {
            try (FileInputStream fis = new FileInputStream(file.toFile())) {
                byte[] buf = new byte[4096];
                ByteArrayOutputStream firstChunk = new ByteArrayOutputStream();
                int n;
                long count = 0;
                while ((n = fis.read(buf)) != -1) {
                    count += n;
                    if (firstChunk.size() < 240) {
                        firstChunk.write(buf, 0, Math.min(n, 240 - firstChunk.size()));
                    }
                }
                byteTotal = count;
                if (i == 0) bytePreview = firstChunk.toString(StandardCharsets.UTF_8);
            }
        }
        double byteMs = (System.nanoTime() - t0) / 1_000_000.0 / iter;
        double byteSpeed = speedMbS(size, byteMs);

        // 2) FileInputStream - doc tung byte 1 (de minh hoa loi dau tieng Viet khi ep (char)b)
        String rawCharMistakePreview = "";
        long singleByteCount = 0;
        long t1 = System.nanoTime();
        try (FileInputStream fis = new FileInputStream(file.toFile())) {
            StringBuilder sb = new StringBuilder();
            int b;
            while ((b = fis.read()) != -1) {
                singleByteCount++;
                if (sb.length() < 120) sb.append((char) b);
            }
            rawCharMistakePreview = sb.toString();
        }
        double singleByteMs = (System.nanoTime() - t1) / 1_000_000.0;
        double singleByteSpeed = speedMbS(size, singleByteMs);

        // 3) FileReader (UTF-8) - doc mang ky tu
        long charTotal = 0;
        String charPreview = "";
        long t2 = System.nanoTime();
        for (int i = 0; i < iter; i++) {
            try (FileReader fr = new FileReader(file.toFile(), StandardCharsets.UTF_8)) {
                char[] cbuf = new char[4096];
                StringBuilder sb = new StringBuilder();
                int n;
                long count = 0;
                while ((n = fr.read(cbuf)) != -1) {
                    count += n;
                    if (sb.length() < 180) sb.append(cbuf, 0, Math.min(n, 180 - sb.length()));
                }
                charTotal = count;
                if (i == 0) charPreview = sb.toString();
            }
        }
        double charMs = (System.nanoTime() - t2) / 1_000_000.0 / iter;
        double charSpeed = speedMbS(size, charMs);

        boolean hasVn = (content != null && content.chars().anyMatch(c -> c > 127))
                || bytePreview.chars().anyMatch(c -> c > 127);

        List<StreamResult> results = List.of(
                new StreamResult("FILE_INPUT_STREAM_BUF", size, byteTotal, round3(byteMs), round3(byteSpeed),
                        bytePreview, "Đọc theo khối byte[4096] rồi decode UTF-8", true),
                new StreamResult("FILE_INPUT_STREAM_1BYTE", size, singleByteCount, round3(singleByteMs), round3(singleByteSpeed),
                        rawCharMistakePreview, "Đọc từng byte rồi ép (char) -> chậm & dễ lỗi dấu tiếng Việt", !hasVn),
                new StreamResult("FILE_READER_UTF8", size, charTotal, round3(charMs), round3(charSpeed),
                        charPreview, "Đọc trực tiếp ký tự UTF-8, giữ nguyên dấu tiếng Việt", true)
        );

        DemoSession session = sessionRepo.save(new DemoSession(1, "Luồng byte vs Luồng ký tự", runBy, "WEB"));
        for (StreamResult r : results) {
            IoBenchmarkLog log = new IoBenchmarkLog();
            log.setSession(session);
            log.setStreamType(r.streamType());
            log.setFileName(file.getFileName().toString());
            log.setFileSizeBytes(size);
            log.setBufferSizeBytes(r.streamType().equals("FILE_INPUT_STREAM_1BYTE") ? 1 : 4096);
            log.setCharsetName(r.streamType().equals("FILE_READER_UTF8") ? "UTF-8" : "RAW_BYTES");
            log.setDurationMs(BigDecimal.valueOf(r.durationMs()).setScale(3, RoundingMode.HALF_UP));
            log.setSpeedMbS(BigDecimal.valueOf(r.speedMbS()).setScale(3, RoundingMode.HALF_UP));
            log.setIntegrityOk(r.vietnameseIntact());
            logRepo.save(log);
        }

        return new CompareResponse(session.getId(), file.getFileName().toString(), size, iter, results);
    }

    private static double speedMbS(long bytes, double ms) {
        if (ms <= 0.0001) return 0;
        return (bytes / (1024.0 * 1024.0)) / (ms / 1000.0);
    }

    private static double round3(double v) {
        return Math.round(v * 1000.0) / 1000.0;
    }
}
