package vn.musicapp.nail.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.musicapp.nail.dto.request.ExperienceTypeRequest;
import vn.musicapp.nail.dto.response.ExperienceTypeResponse;
import vn.musicapp.nail.entity.ExperienceType;
import vn.musicapp.nail.exception.ApiException;
import vn.musicapp.nail.exception.ErrorCode;
import vn.musicapp.nail.repository.ExperienceTypeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExperienceTypeService {

    private final ExperienceTypeRepository experienceTypeRepository;

    @Transactional(readOnly = true)
    public List<ExperienceTypeResponse> findAll() {
        return experienceTypeRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ExperienceTypeResponse create(ExperienceTypeRequest request) {
        if (experienceTypeRepository.existsByName(request.getName())) {
            throw new ApiException(ErrorCode.EXPERIENCE_TYPE_NAME_DUPLICATE,
                    "Experience type name already exists: " + request.getName());
        }
        ExperienceType entity = ExperienceType.builder()
                .name(request.getName())
                .description(request.getDescription())
                .displayOrder(request.getDisplayOrder() != null ? request.getDisplayOrder() : 0)
                .active(true)
                .build();
        return toResponse(experienceTypeRepository.save(entity));
    }

    @Transactional
    public ExperienceTypeResponse update(String id, ExperienceTypeRequest request) {
        ExperienceType entity = findEntityById(id);

        if (request.getName() != null && !entity.getName().equals(request.getName())
                && experienceTypeRepository.existsByName(request.getName())) {
            throw new ApiException(ErrorCode.EXPERIENCE_TYPE_NAME_DUPLICATE,
                    "Experience type name already exists: " + request.getName());
        }

        if (request.getName() != null) entity.setName(request.getName());
        if (request.getDescription() != null) entity.setDescription(request.getDescription());
        if (request.getDisplayOrder() != null) entity.setDisplayOrder(request.getDisplayOrder());

        return toResponse(experienceTypeRepository.save(entity));
    }

    @Transactional
    public void delete(String id) {
        ExperienceType entity = findEntityById(id);
        entity.setActive(false);
        experienceTypeRepository.save(entity);
    }

    public ExperienceType findEntityById(String id) {
        return experienceTypeRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.EXPERIENCE_TYPE_NOT_FOUND,
                        "Experience type not found: " + id));
    }

    public ExperienceTypeResponse toResponse(ExperienceType e) {
        return ExperienceTypeResponse.builder()
                .id(e.getId()).name(e.getName()).description(e.getDescription())
                .active(e.isActive()).displayOrder(e.getDisplayOrder())
                .createdAt(e.getCreatedAt()).build();
    }
}
