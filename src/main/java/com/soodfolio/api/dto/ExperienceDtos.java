package com.soodfolio.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;
import java.util.UUID;

public class ExperienceDtos {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExperienceRequestDto {
        @NotBlank(message = "{validation.role.not_blank}")
        @Size(max = 255)
        private String roleTitle;

        @NotBlank(message = "{validation.company.not_blank}")
        @Size(max = 255)
        private String companyName;

        @Pattern(regexp = "^$|^https?://.*", message = "{validation.url.invalid}")
        private String companyUrl;

        @Size(max = 255)
        private String location;

        @NotBlank(message = "{validation.period.not_blank}")
        @Size(max = 100)
        private String periodText;

        private String description;
        private List<String> highlights;
        private List<String> skillsUsed;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ExperienceReorderRequestDto {
        @NotEmpty(message = "{validation.reorder.ids.not_empty}")
        private List<UUID> experienceIds;
    }
}
