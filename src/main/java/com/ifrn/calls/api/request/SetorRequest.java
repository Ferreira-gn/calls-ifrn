package com.ifrn.calls.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SetorRequest(@NotBlank @Size(max = 120) String nome,
                           @NotBlank @Size(max = 20) String sigla) {}
