package com.ifrn.calls.api.request;

import com.ifrn.calls.model.Prioridade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChamadoRequest(
  @NotBlank @Size(max = 200) String titulo,
  @NotBlank String descricao,
  @NotBlank @Size(max = 200) String local,
  Prioridade prioridade,
  @NotNull Long categoriaId
) {}
