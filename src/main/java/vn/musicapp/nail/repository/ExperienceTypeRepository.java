package vn.musicapp.nail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.musicapp.nail.entity.ExperienceType;

import java.util.List;

public interface ExperienceTypeRepository extends JpaRepository<ExperienceType, String> {

    List<ExperienceType> findByActiveTrueOrderByDisplayOrderAsc();

    boolean existsByName(String name);
}
