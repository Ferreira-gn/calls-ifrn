package com.ifrn.calls.api.request;

import jakarta.validation.constraints.NotNull;

public record AcaoRequest(@NotNull Long usuarioId, String solucao) {}
