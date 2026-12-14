package com.ifrn.calls.api.response;

public record CategoriaResponse(
  Long id,
  String nome,
  String descricao,
  Long setorId
) {}
