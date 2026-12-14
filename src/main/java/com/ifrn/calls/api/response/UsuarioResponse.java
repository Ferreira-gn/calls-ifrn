package com.ifrn.calls.api.response;

import com.ifrn.calls.model.TipoUsuario;

public record UsuarioResponse(
  Long id,
  String nome,
  String email,
  String matricula,
  TipoUsuario tipo,
  Long setorId
) {}
