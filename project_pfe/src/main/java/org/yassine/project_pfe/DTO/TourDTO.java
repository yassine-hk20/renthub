package org.yassine.project_pfe.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TourDTO {
    private Long id;
    private LocalDate date;
    private LocalTime time;
    private Long landlordId;
    private String landlordName;
    private Long tenantId;
    private String tenantName;
}
