package org.yassine.project_pfe.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PropertyDTO {
    private Long id;
    private Double size;
    private String type;
    private Double rent;
    private String address;
    private Boolean available;
    private String description;
    private Double averageRating;
    private String photos; // Comma-separated filenames
    private List<ReviewDTO> reviews;
    private Long landlordId;
    private String landlordName;
}
