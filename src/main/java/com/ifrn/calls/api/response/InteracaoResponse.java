package com.ifrn.calls.api.response;

import java.time.LocalDateTime;

public record InteracaoResponse(
  Long id,
  String texto,
  LocalDateTime dataHora,
  Long autorId,
  String autorNome
) {}
