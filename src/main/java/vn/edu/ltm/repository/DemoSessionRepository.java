package vn.edu.ltm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.ltm.entity.DemoSession;
import java.util.List;

public interface DemoSessionRepository extends JpaRepository<DemoSession, Long> {
    List<DemoSession> findTop50ByOrderByStartedAtDesc();
    List<DemoSession> findTop50ByTopicNoOrderByStartedAtDesc(Integer topicNo);
    long countByTopicNo(Integer topicNo);
}
