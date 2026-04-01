package vn.musicapp.nail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.musicapp.nail.entity.SessionHistory;

import java.util.List;

public interface SessionHistoryRepository extends JpaRepository<SessionHistory, String> {

    List<SessionHistory> findByCustomerIdOrderByUsedAtDesc(String customerId);
}
