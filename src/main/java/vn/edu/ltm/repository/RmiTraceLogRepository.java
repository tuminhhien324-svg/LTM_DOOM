package vn.edu.ltm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ltm.entity.RmiTraceLog;
import java.util.List;

public interface RmiTraceLogRepository extends JpaRepository<RmiTraceLog, Long> {
    List<RmiTraceLog> findBySessionIdOrderByStepOrderAsc(Long sessionId);
    List<RmiTraceLog> findTop50ByOrderByCreatedAtDesc();
}
