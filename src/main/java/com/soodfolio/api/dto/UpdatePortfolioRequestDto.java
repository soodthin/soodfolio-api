package com.soodfolio.api.dto;

import com.soodfolio.api.dto.PortfolioResponseDto.SocialLinkDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePortfolioRequestDto {

    @Size(max = 255)
    private String fullName;

    @Pattern(regexp = "^$|^(https?://|/uploads/|/api/v1/uploads/|/images/).*", message = "{validation.url.invalid}")
    private String avatarUrl;

    @NotBlank(message = "{validation.portfolio.title.not_blank}")
    @Size(max = 255)
    private String title;

    @Size(max = 255)
    private String tagline;

    private String bio;

    @Size(max = 100)
    private String statusText;

    @Pattern(regexp = "^$|^(https?://|/api/v1/uploads/).*", message = "{validation.url.invalid}")
    private String resumeUrl;

    @Size(max = 20)
    private String themeMode;

    @Size(max = 10000)
    private String themeConfig;

    @Builder.Default
    private boolean showExperience = true;

    @Builder.Default
    private boolean showProjects = true;

    @Builder.Default
    private boolean showSkills = true;

    @Builder.Default
    private boolean showEducation = true;

    @Builder.Default
    private boolean showContact = true;

    private List<@Valid SocialLinkDto> socialLinks;
}
