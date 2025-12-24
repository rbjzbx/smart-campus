package io.sxw.admin.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class NoticeDTO {
    private Long id;
    @NotBlank
    private String type; // IMPORTANT/COLLEGE/EVENT
    @NotBlank
    private String title;
    @NotBlank
    private String content;
}