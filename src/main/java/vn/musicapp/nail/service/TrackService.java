package vn.musicapp.nail.service;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourceRegion;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.musicapp.nail.dto.request.TrackUpdateRequest;
import vn.musicapp.nail.dto.response.TrackResponse;
import vn.musicapp.nail.entity.ExperienceType;
import vn.musicapp.nail.entity.ScentCategory;
import vn.musicapp.nail.entity.Track;
import vn.musicapp.nail.exception.ApiException;
import vn.musicapp.nail.exception.ErrorCode;
import vn.musicapp.nail.repository.ScentCategoryRepository;
import vn.musicapp.nail.repository.TrackRepository;
import vn.musicapp.nail.util.FileStorageUtil;

import java.io.IOException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TrackService {

    private final TrackRepository trackRepository;
    private final ScentCategoryRepository categoryRepository;
    private final ExperienceTypeService experienceTypeService;
    private final FileStorageUtil fileStorageUtil;

    @Transactional
    public TrackResponse upload(String categoryId, MultipartFile file, String title,
                                String experienceTypeId, Integer trackOrder) {
        ScentCategory category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ApiException(ErrorCode.CATEGORY_NOT_FOUND,
                        "Category not found: " + categoryId));
        ExperienceType experienceType = experienceTypeService.findEntityById(experienceTypeId);

        if (file.isEmpty()) throw new ApiException(ErrorCode.TRACK_FILE_EMPTY);

        String filePath;
        try {
            filePath = fileStorageUtil.saveTrack(file, categoryId);
        } catch (IOException e) {
            throw new ApiException(ErrorCode.TRACK_FILE_SAVE_FAILED,
                    "Failed to save file: " + e.getMessage());
        }

        Track track = Track.builder()
                .category(category).experienceType(experienceType)
                .title(title).filePath(filePath)
                .trackOrder(trackOrder != null ? trackOrder : 0).active(true)
                .build();
        return toResponse(trackRepository.save(track));
    }

    @Transactional
    public TrackResponse update(String id, TrackUpdateRequest request) {
        Track track = findEntityById(id);
        if (request.getTitle() != null) track.setTitle(request.getTitle());
        if (request.getTrackOrder() != null) track.setTrackOrder(request.getTrackOrder());
        if (request.getActive() != null) track.setActive(request.getActive());
        if (request.getExperienceTypeId() != null) {
            track.setExperienceType(experienceTypeService.findEntityById(request.getExperienceTypeId()));
        }
        return toResponse(trackRepository.save(track));
    }

    @Transactional
    public void delete(String id) {
        Track track = findEntityById(id);
        fileStorageUtil.deleteFile(track.getFilePath());
        trackRepository.delete(track);
    }

    public ResourceRegion streamTrack(String id, HttpHeaders headers) throws IOException {
        Track track = findEntityById(id);
        Resource resource = fileStorageUtil.getResource(track.getFilePath());
        long contentLength = resource.contentLength();

        Optional<HttpRange> range = headers.getRange().stream().findFirst();
        if (range.isPresent()) {
            long start  = range.get().getRangeStart(contentLength);
            long end    = range.get().getRangeEnd(contentLength);
            long length = Math.min(2L * 1024 * 1024, end - start + 1);
            return new ResourceRegion(resource, start, length);
        }
        return new ResourceRegion(resource, 0, Math.min(2L * 1024 * 1024, contentLength));
    }

    public Track findEntityById(String id) {
        return trackRepository.findById(id)
                .orElseThrow(() -> new ApiException(ErrorCode.TRACK_NOT_FOUND,
                        "Track not found: " + id));
    }

    private TrackResponse toResponse(Track t) {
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
