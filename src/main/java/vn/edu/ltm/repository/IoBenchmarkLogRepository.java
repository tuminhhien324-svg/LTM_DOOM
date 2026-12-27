package vn.edu.ltm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ltm.entity.IoBenchmarkLog;
import java.util.List;

public interface IoBenchmarkLogRepository extends JpaRepository<IoBenchmarkLog, Long> {
    List<IoBenchmarkLog> findBySessionIdOrderByIdAsc(Long sessionId);
    List<IoBenchmarkLog> findTop30ByOrderByCreatedAtDesc();
}
