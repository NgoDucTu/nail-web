package vn.musicapp.nail.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.musicapp.nail.dto.request.CategoryRequest;
import vn.musicapp.nail.dto.response.CategoryResponse;
import vn.musicapp.nail.dto.response.TrackResponse;
import vn.musicapp.nail.entity.ScentCategory;
import vn.musicapp.nail.entity.Track;
import vn.musicapp.nail.exception.ApiException;
import vn.musicapp.nail.exception.ErrorCode;
import vn.musicapp.nail.repository.ScentCategoryRepository;
import vn.musicapp.nail.repository.TrackRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final ScentCategoryRepository categoryRepository;
    private final TrackRepository trackRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll()
                .stream().map(this::toResponseWithTracks).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        ScentCategory category = ScentCategory.builder()
                .name(request.getName()).description(request.getDescription())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .active(true).build();
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(String id, CategoryRequest request) {
        ScentCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.CATEGORY_NOT_FOUND,
                        "Category not found: " + id));
        if (request.getName() != null) category.setName(request.getName());
        if (request.getDescription() != null) category.setDescription(request.getDescription());
        if (request.getDisplayOrder() != null) category.setDisplayOrder(request.getDisplayOrder());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public void delete(String id) {
        ScentCategory category = categoryRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.CATEGORY_NOT_FOUND,
                        "Category not found: " + id));
        category.setActive(false);
        categoryRepository.save(category);
    }

    private CategoryResponse toResponseWithTracks(ScentCategory c) {
        List<TrackResponse> tracks = trackRepository
                .findByCategoryIdOrderByTrackOrderAsc(c.getId())
                .stream().map(this::toTrackResponse).toList();
        return CategoryResponse.builder()
                .id(c.getId()).name(c.getName()).description(c.getDescription())
                .active(c.isActive()).displayOrder(c.getDisplayOrder())
                .createdAt(c.getCreatedAt()).tracks(tracks).build();
    }

    private CategoryResponse toResponse(ScentCategory c) {
        return CategoryResponse.builder()
                .id(c.getId()).name(c.getName()).description(c.getDescription())
                .active(c.isActive()).displayOrder(c.getDisplayOrder())
                .createdAt(c.getCreatedAt()).build();
    }

    private TrackResponse toTrackResponse(Track t) {
        return TrackResponse.builder()
                .id(t.getId()).categoryId(t.getCategory().getId())
                .title(t.getTitle()).filePath(t.getFilePath())
                .durationSeconds(t.getDurationSeconds())
                .experienceTypeId(t.getExperienceType() != null ? t.getExperienceType().getId() : null)
                .experienceTypeName(t.getExperienceType() != null ? t.getExperienceType().getName() : null)
                .trackOrder(t.getTrackOrder()).active(t.isActive())
                .uploadedAt(t.getUploadedAt()).build();
    }
}
