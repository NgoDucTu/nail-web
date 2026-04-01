package vn.musicapp.nail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import vn.musicapp.nail.entity.Session;
import vn.musicapp.nail.entity.SessionStatus;

import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<Session, String> {

    List<Session> findByStatus(SessionStatus status);

    List<Session> findByStatusIn(List<SessionStatus> statuses);

    // Tìm session đang chạy theo seatNumber của iPad
    @Query("SELECT s FROM Session s WHERE s.ipad.seatNumber = :seatNumber " +
           "AND s.status IN ('WAITING', 'ACTIVE')")
    Optional<Session> findActiveByIpadSeatNumber(@Param("seatNumber") Integer seatNumber);

    // Kiểm tra iPad có session đang chạy không
    @Query("SELECT s FROM Session s WHERE s.ipad.id = :ipadId " +
           "AND s.status IN ('WAITING', 'ACTIVE')")
    Optional<Session> findActiveByIpadId(@Param("ipadId") String ipadId);
}
