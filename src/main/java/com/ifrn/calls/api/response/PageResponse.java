package com.ifrn.calls.api.response;

import java.util.List;

public record PageResponse<T>(
  List<T> itens,
  int pagina,
  int tamanho,
  long totalElementos,
  int totalPaginas
) {}
