package vn.musicapp.nail.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.musicapp.nail.entity.ScentCategory;

import java.util.List;

public interface ScentCategoryRepository extends JpaRepository<ScentCategory, String> {

    List<ScentCategory> findByActiveTrueOrderByDisplayOrderAsc();
}
