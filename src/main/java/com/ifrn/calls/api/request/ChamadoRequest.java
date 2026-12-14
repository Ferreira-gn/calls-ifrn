package com.ifrn.calls.api.request;

import com.ifrn.calls.model.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChamadoRequest(
  @NotBlank String titulo,
  @NotBlank String descricao,
  @NotBlank String local,
  Prioridade prioridade,
  @NotNull Long categoriaId,
  @NotNull Long solicitanteId
) {}
