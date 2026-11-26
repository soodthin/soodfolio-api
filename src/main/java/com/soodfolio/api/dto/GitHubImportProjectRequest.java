package com.soodfolio.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request payload to import a GitHub repository as a portfolio project slide")
public class GitHubImportProjectRequest {

    @NotBlank(message = "Tên repository không được để trống")
    @Size(max = 255)
    @Schema(description = "GitHub repository name", example = "soodfolio-api", requiredMode = Schema.RequiredMode.REQUIRED)
    private String repoName;

    @Pattern(regexp = "^$|^https?://.*", message = "{validation.url.invalid}")
    @Schema(description = "GitHub repository URL", example = "https://github.com/octocat/soodfolio-api")
    private String githubUrl;

    @Schema(description = "Project description or summary", example = "High-performance Spring Boot 3 API for SoodFolio")
    private String description;

    @Schema(description = "Primary language", example = "Java")
    private String language;

    @Builder.Default
    @Schema(description = "List of repository topics / technologies", example = "[\"spring-boot\", \"postgresql\", \"docker\"]")
    private List<String> topics = new ArrayList<>();

    @Pattern(regexp = "^$|^https?://.*", message = "{validation.url.invalid}")
    @Schema(description = "Live demo or production URL", example = "https://api.soodfolio.dev")
    private String liveUrl;

    @Size(max = 100)
    @Schema(description = "Role played in the project", example = "Backend Lead")
    private String role;

    @Size(max = 100)
    @Schema(description = "Development timeframe or period text", example = "2024 - Present")
    private String periodText;
}
