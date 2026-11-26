package com.soodfolio.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdatePortfolioStatusRequestDto {

    @NotNull(message = "isPublished is required")
    @JsonProperty("isPublished")
    private Boolean isPublished;
}
