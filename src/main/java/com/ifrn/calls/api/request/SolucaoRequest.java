package com.ifrn.calls.api.request;

import jakarta.validation.constraints.NotBlank;

public record SolucaoRequest(@NotBlank String solucao) {}
