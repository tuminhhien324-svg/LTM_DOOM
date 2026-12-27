package vn.edu.ltm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ltm.entity.UdpPingLog;
import java.util.List;

public interface UdpPingLogRepository extends JpaRepository<UdpPingLog, Long> {
    List<UdpPingLog> findTop30ByOrderByCreatedAtDesc();
}
