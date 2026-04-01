package vn.musicapp.nail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.musicapp.nail.entity.IpadDevice;

import java.util.Optional;

public interface IpadDeviceRepository extends JpaRepository<IpadDevice, String> {

    Optional<IpadDevice> findBySeatNumber(Integer seatNumber);

    boolean existsBySeatNumber(Integer seatNumber);
}
