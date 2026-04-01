package vn.musicapp.nail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.musicapp.nail.entity.Track;

import java.util.List;

public interface TrackRepository extends JpaRepository<Track, String> {

    List<Track> findByCategoryIdOrderByTrackOrderAsc(String categoryId);

    List<Track> findByCategoryIdAndActiveTrueOrderByTrackOrderAsc(String categoryId);
}
