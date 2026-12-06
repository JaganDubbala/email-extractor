package com.jagan.emailextractor;

import jakarta.validation.constraints.NotBlank;

public record ExtractInput(@NotBlank String sourceName, @NotBlank String text) {

}
