package vn.edu.ltm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ltm.entity.TcpMessageLog;
import java.util.List;

public interface TcpMessageLogRepository extends JpaRepository<TcpMessageLog, Long> {
    List<TcpMessageLog> findBySessionIdOrderByIdAsc(Long sessionId);
    List<TcpMessageLog> findTop50ByServerModeOrderByCreatedAtDesc(String serverMode);
}
