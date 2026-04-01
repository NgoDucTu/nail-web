package vn.musicapp.nail.dto.request;

import lombok.Data;

@Data
public class TrackUpdateRequest {

    private String title;
    private String experienceTypeId;
    private Integer trackOrder;
    private Boolean active;
}
