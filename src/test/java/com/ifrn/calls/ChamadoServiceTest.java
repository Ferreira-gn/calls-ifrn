package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.ifrn.calls.api.request.SolucaoRequest;
import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.request.ChamadoFiltro;
import com.ifrn.calls.api.request.InteracaoRequest;
import com.ifrn.calls.api.response.InteracaoResponse;
import com.ifrn.calls.exception.RegraNegocioException;
import com.ifrn.calls.mapper.ChamadoMapperImpl;
import com.ifrn.calls.mapper.InteracaoMapperImpl;
import com.ifrn.calls.model.Categoria;
import com.ifrn.calls.model.Chamado;
import com.ifrn.calls.model.Interacao;
import com.ifrn.calls.model.Setor;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.model.TipoUsuario;
import com.ifrn.calls.model.Usuario;
import com.ifrn.calls.repository.CategoriaRepository;
import com.ifrn.calls.repository.ChamadoRepository;
import com.ifrn.calls.repository.InteracaoRepository;
import com.ifrn.calls.repository.UsuarioRepository;
import com.ifrn.calls.service.ChamadoService;
import com.ifrn.calls.service.CurrentUser;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class ChamadoServiceTest {
    @Mock
    private CategoriaRepository categorias;
    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private ChamadoRepository chamados;
    @Mock
    private InteracaoRepository interacoes;
    @Mock
    private CurrentUser currentUser;

    private ChamadoService service;
    private Setor setor;
    private Categoria categoria;
    private Usuario solicitante;
    private Usuario tecnico;
    private Chamado chamado;

    @BeforeEach
    void setUp() {
        var interacaoMapper = new InteracaoMapperImpl();
        service = new ChamadoService(categorias, usuarios, chamados, interacoes,
                new ChamadoMapperImpl(interacaoMapper), interacaoMapper, currentUser);

        setor = new Setor();
        setor.setId(10L);
        setor.setNome("Tecnologia");
        setor.setSigla("COTIC");

        categoria = new Categoria();
        categoria.setId(20L);
        categoria.setNome("Rede");
        categoria.setSetor(setor);

        solicitante = usuario(1L, "Solicitante", TipoUsuario.SOLICITANTE, null);
        tecnico = usuario(2L, "Técnico", TipoUsuario.TECNICO, setor);

        chamado = new Chamado();
        chamado.setId(30L);
        chamado.setTitulo("Sem internet");
        chamado.setDescricao("Laboratório sem conexão");
        chamado.setLocal("Lab 1");
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setSolicitante(solicitante);
        chamado.setCategoria(categoria);
    }

    @Test
    void deveAbrirChamadoComPrioridadeMediaEStatusAberto() {
        when(currentUser.require()).thenReturn(solicitante);
        when(categorias.findById(20L)).thenReturn(Optional.of(categoria));
        when(chamados.save(any(Chamado.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.openChamado(new ChamadoRequest(
                "Sem internet", "Laboratório sem conexão", "Lab 1", null, 20L));

        assertThat(response.status()).isEqualTo(StatusChamado.ABERTO);
        assertThat(response.prioridade()).isEqualTo(com.ifrn.calls.model.Prioridade.MEDIA);
        assertThat(response.dataAbertura()).isNotNull();
    }

    @Test
    void deveImpedirAberturaPorTecnico() {
        when(currentUser.require()).thenReturn(tecnico);

        assertThatThrownBy(() -> service.openChamado(new ChamadoRequest(
                "Título", "Descrição", "Lab 1", null, 20L)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Apenas solicitantes podem abrir chamados");

        verify(chamados, never()).save(any());
    }

    @Test
    void devePermitirAtribuicaoAoTecnicoDoMesmoSetor() {
        when(chamados.findById(30L)).thenReturn(Optional.of(chamado));
        when(currentUser.require()).thenReturn(tecnico);
        when(chamados.save(chamado)).thenReturn(chamado);

        var response = service.assignChamado(30L);

        assertThat(response.status()).isEqualTo(StatusChamado.EM_ATENDIMENTO);
        assertThat(response.tecnicoId()).isEqualTo(2L);
        verify(chamados).save(chamado);
    }

    @Test
    void deveImpedirAtribuicaoDeTecnicoDeOutroSetor() {
        Setor outroSetor = new Setor();
        outroSetor.setId(99L);
        Usuario tecnicoDeOutroSetor = usuario(3L, "Outro técnico", TipoUsuario.TECNICO, outroSetor);
        when(chamados.findById(30L)).thenReturn(Optional.of(chamado));
        when(currentUser.require()).thenReturn(tecnicoDeOutroSetor);

        assertThatThrownBy(() -> service.assignChamado(30L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Técnico não pertence ao setor da categoria");
    }

    @Test
    void deveResolverChamadoSomenteComSolucao() {
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        chamado.setTecnico(tecnico);
        when(chamados.findById(30L)).thenReturn(Optional.of(chamado));
        when(currentUser.require()).thenReturn(tecnico);
        when(chamados.save(chamado)).thenReturn(chamado);

        var response = service.resolveChamado(30L, new SolucaoRequest("Reiniciado o roteador"));

        assertThat(response.status()).isEqualTo(StatusChamado.RESOLVIDO);
        assertThat(response.solucao()).isEqualTo("Reiniciado o roteador");
        assertThat(response.dataFechamento()).isNotNull();
        verify(chamados).save(chamado);
    }

    @Test
    void deveImpedirResolucaoSemSolucao() {
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        chamado.setTecnico(tecnico);
        when(chamados.findById(30L)).thenReturn(Optional.of(chamado));
        when(currentUser.require()).thenReturn(tecnico);

        assertThatThrownBy(() -> service.resolveChamado(30L, new SolucaoRequest(" ")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Solução é obrigatória");
    }

    @Test
    void deveImpedirResolucaoPorTecnicoDeOutroSetor() {
        Setor outroSetor = new Setor();
        outroSetor.setId(99L);
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        chamado.setTecnico(usuario(2L, "Técnico", TipoUsuario.TECNICO, outroSetor));
        when(chamados.findById(30L)).thenReturn(Optional.of(chamado));
        when(currentUser.require()).thenReturn(chamado.getTecnico());

        assertThatThrownBy(() -> service.resolveChamado(30L, new SolucaoRequest("Resolvido")))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Técnico não pertence ao setor da categoria");
        verify(chamados, never()).save(any());
    }

    @Test
    void devePermitirCancelamentoPeloSolicitanteEnquantoAberto() {
        when(chamados.findById(30L)).thenReturn(Optional.of(chamado));
        when(currentUser.require()).thenReturn(solicitante);
        when(chamados.save(chamado)).thenReturn(chamado);

        var response = service.cancelChamado(30L);

        assertThat(response.status()).isEqualTo(StatusChamado.CANCELADO);
        assertThat(response.dataFechamento()).isNotNull();
        verify(chamados).save(chamado);
    }

    @Test
    void naoCancelaChamadoEmAtendimento() {
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        when(chamados.findById(30L)).thenReturn(Optional.of(chamado));
        when(currentUser.require()).thenReturn(solicitante);

        assertThatThrownBy(() -> service.cancelChamado(30L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Somente chamados abertos podem ser cancelados");
        verify(chamados, never()).save(any());
    }

    @Test
    void devePermitirInteracaoApenasDeParticipante() {
        chamado.setTecnico(tecnico);
        when(chamados.findById(30L)).thenReturn(Optional.of(chamado));
        when(currentUser.require()).thenReturn(tecnico);
        when(interacoes.save(any(Interacao.class))).thenAnswer(invocation -> {
            Interacao interacao = invocation.getArgument(0);
            interacao.setId(40L);
            return interacao;
        });

        InteracaoResponse response = service.addInteracao(30L,
                new InteracaoRequest("Estou verificando o equipamento"));

        assertThat(response.id()).isEqualTo(40L);
        assertThat(response.autorId()).isEqualTo(2L);
    }

    @Test
    void solicitanteNaoConsultaChamadoDeOutroUsuario() {
        Usuario outro = usuario(99L, "Outro", TipoUsuario.SOLICITANTE, null);
        when(chamados.findById(30L)).thenReturn(Optional.of(chamado));
        when(currentUser.require()).thenReturn(outro);

        assertThatThrownBy(() -> service.findChamado(30L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Chamado não pertence ao solicitante");
    }

    @Test
    void tecnicoListaSomenteChamadosDoProprioSetor() {
        PageRequest pageable = PageRequest.of(0, 10);
        ChamadoFiltro filtro = new ChamadoFiltro(StatusChamado.ABERTO, null, 10L,
                null, null, null, null, null);
        when(currentUser.require()).thenReturn(tecnico);
        when(chamados.findByFilters(filtro, pageable))
                .thenReturn(new PageImpl<>(List.of(chamado), pageable, 1));

        var page = service.findDoSetor(StatusChamado.ABERTO, pageable);

        assertThat(page.getContent()).hasSize(1);
        verify(chamados).findByFilters(filtro, pageable);
    }

    @Test
    void devePreservarMetadadosDaPaginaAoConverterChamados() {
        PageRequest pageable = PageRequest.of(1, 1);
        ChamadoFiltro filtro = new ChamadoFiltro(null, null, null, null,
                null, null, null, null);
        when(chamados.findByFilters(filtro, pageable))
                .thenReturn(new PageImpl<>(List.of(chamado), pageable, 3));

        Page<?> result = service.findChamados(filtro, pageable);

        assertThat(result.getNumber()).isEqualTo(1);
        assertThat(result.getSize()).isEqualTo(1);
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getContent()).hasSize(1);
        verify(chamados).findByFilters(filtro, pageable);
    }

    private Usuario usuario(Long id, String nome, TipoUsuario tipo, Setor setor) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome(nome);
        usuario.setTipo(tipo);
        usuario.setSetor(setor);
        return usuario;
    }
}
