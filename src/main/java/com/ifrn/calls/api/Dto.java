package com.ifrn.calls.api;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import com.ifrn.calls.model.Prioridade;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.model.TipoUsuario;

public final class Dto {
    private Dto() {
    }

    public record PageResponse<T>(List<T> itens, int pagina, int tamanho,
                                  long totalElementos, int totalPaginas) {
    }

    public record SetorRequest(@NotBlank String nome, @NotBlank String sigla) {
    }

    public record CategoriaRequest(@NotBlank String nome, String descricao,
                                   @NotNull Long setorId) {
    }

    public record UsuarioRequest(@NotBlank String nome, @NotBlank @Email String email,
                                 String matricula, @NotNull TipoUsuario tipo, Long setorId) {
    }

    public record ChamadoRequest(@NotBlank String titulo, @NotBlank String descricao,
                                 @NotBlank String local, Prioridade prioridade,
                                 @NotNull Long categoriaId, @NotNull Long solicitanteId) {
    }

    public record AcaoRequest(@NotNull Long usuarioId, String solucao) {
    }

    public record InteracaoRequest(@NotBlank String texto, @NotNull Long autorId) {
    }

    public record SetorResponse(Long id, String nome, String sigla) {
    }

    public record CategoriaResponse(Long id, String nome, String descricao, Long setorId) {
    }

    public record UsuarioResponse(Long id, String nome, String email, String matricula,
                                  TipoUsuario tipo, Long setorId) {
    }

    public record InteracaoResponse(Long id, String texto, LocalDateTime dataHora,
                                    Long autorId, String autorNome) {
    }

    public record ChamadoResponse(Long id, String titulo, String descricao, String local,
                                  Prioridade prioridade, StatusChamado status,
                                  LocalDateTime dataAbertura, LocalDateTime dataFechamento,
                                  String solucao, Long solicitanteId, Long categoriaId,
                                  Long setorId, Long tecnicoId,
                                  List<InteracaoResponse> interacoes) {
    }
}
