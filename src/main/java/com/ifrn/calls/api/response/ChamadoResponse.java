package com.ifrn.calls.api.response;

import com.ifrn.calls.model.Prioridade;
import com.ifrn.calls.model.StatusChamado;
import java.time.LocalDateTime;
import java.util.List;

public record ChamadoResponse(
  Long id,
  String titulo,
  String descricao,
  String local,
  Prioridade prioridade,
  StatusChamado status,
  LocalDateTime dataAbertura,
  LocalDateTime dataFechamento,
  String solucao,
  Long solicitanteId,
  Long categoriaId,
  Long setorId,
  Long tecnicoId,
  List<InteracaoResponse> interacoes
) {}
