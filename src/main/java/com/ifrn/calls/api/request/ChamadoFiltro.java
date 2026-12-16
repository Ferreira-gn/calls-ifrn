package com.ifrn.calls.api.request;

import com.ifrn.calls.model.Prioridade;
import com.ifrn.calls.model.StatusChamado;
import java.time.LocalDateTime;

public record ChamadoFiltro(
  StatusChamado status,
  Prioridade prioridade,
  Long setorId,
  Long categoriaId,
  Long solicitanteId,
  Long tecnicoId,
  LocalDateTime dataInicio,
  LocalDateTime dataFim
) {
  public static ChamadoFiltro doSolicitante(Long id, StatusChamado status) {
    return new ChamadoFiltro(status, null, null, null, id, null, null, null);
  }

  public static ChamadoFiltro doTecnico(Long id, StatusChamado status) {
    return new ChamadoFiltro(status, null, null, null, null, id, null, null);
  }
}
