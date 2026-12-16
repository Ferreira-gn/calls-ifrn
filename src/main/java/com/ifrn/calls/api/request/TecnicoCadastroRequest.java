package com.ifrn.calls.api.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TecnicoCadastroRequest(
        @NotBlank @Size(max = 150) String nome,
        @NotBlank @Email @Size(max = 180) String email,
        @Size(max = 40) String matricula,
        @NotNull Long setorId,
        @NotBlank @Size(min = 8, max = 72) String senha) {}
