package com.ifrn.calls.api.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SetorPatchRequest(
        @Pattern(regexp = ".*\\S.*") @Size(max = 120) String nome,
        @Pattern(regexp = ".*\\S.*") @Size(max = 20) String sigla) {
    @AssertTrue(message = "Informe nome ou sigla")
    public boolean isTemAlteracao() {
        return nome != null || sigla != null;
    }
}
