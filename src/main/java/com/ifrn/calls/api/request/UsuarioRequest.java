package com.ifrn.calls.api.request;

import com.ifrn.calls.model.TipoUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioRequest(
  @NotBlank String nome,
  @NotBlank @Email String email,
  String matricula,
  @NotNull TipoUsuario tipo,
  Long setorId
) {}
