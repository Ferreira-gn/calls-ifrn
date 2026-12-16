package com.ifrn.calls;

import static org.assertj.core.api.Assertions.assertThat;

import com.ifrn.calls.api.request.CategoriaRequest;
import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.request.InteracaoRequest;
import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.api.request.SetorPatchRequest;
import com.ifrn.calls.api.request.TecnicoCadastroRequest;
import com.ifrn.calls.api.request.TecnicoAtualizacaoRequest;
import com.ifrn.calls.mapper.CategoriaMapperImpl;
import com.ifrn.calls.mapper.ChamadoMapperImpl;
import com.ifrn.calls.mapper.InteracaoMapperImpl;
import com.ifrn.calls.mapper.SetorMapperImpl;
import com.ifrn.calls.mapper.UsuarioMapperImpl;
import com.ifrn.calls.model.Categoria;
import com.ifrn.calls.model.Chamado;
import com.ifrn.calls.model.Interacao;
import com.ifrn.calls.model.Setor;
import com.ifrn.calls.model.StatusChamado;
import com.ifrn.calls.model.Usuario;
import java.util.List;
import org.junit.jupiter.api.Test;

class MapperTest {
    private final SetorMapperImpl setorMapper = new SetorMapperImpl();
    private final CategoriaMapperImpl categoriaMapper = new CategoriaMapperImpl();
    private final UsuarioMapperImpl usuarioMapper = new UsuarioMapperImpl();
    private final InteracaoMapperImpl interacaoMapper = new InteracaoMapperImpl();
    private final ChamadoMapperImpl chamadoMapper = new ChamadoMapperImpl(interacaoMapper);

    @Test
    void converteListaEAtualizaSemAlterarId() {
        Setor setor = setorMapper.toEntity(new SetorRequest("TI", "TI"));
        setor.setId(10L);

        setorMapper.update(new SetorRequest("Tecnologia", "COTIC"), setor);

        assertThat(setor.getId()).isEqualTo(10L);
        assertThat(setorMapper.toResponseList(List.of(setor)))
                .containsExactly(setorMapper.toResponse(setor));
    }

    @Test
    void atualizacaoParcialDeSetorPreservaCamposOmitidos() {
        Setor setor = setorMapper.toEntity(new SetorRequest("Tecnologia", "TI"));
        setor.setId(10L);

        setorMapper.update(new SetorPatchRequest(null, "COTIC"), setor);

        assertThat(setor.getNome()).isEqualTo("Tecnologia");
        assertThat(setor.getSigla()).isEqualTo("COTIC");
        assertThat(setor.getId()).isEqualTo(10L);
    }

    @Test
    void atualizaCategoriaPreservandoRelacionamentoCarregado() {
        Setor setor = new Setor();
        setor.setId(10L);
        Categoria categoria = categoriaMapper.toEntity(new CategoriaRequest("Rede", "Wi-Fi", 99L));
        assertThat(categoria.getSetor()).isNull();
        categoria.setId(20L);
        categoria.setSetor(setor);

        categoriaMapper.update(new CategoriaRequest("Infraestrutura", null, 99L), categoria);

        assertThat(categoria.getId()).isEqualTo(20L);
        assertThat(categoria.getSetor()).isSameAs(setor);
        assertThat(categoria.getDescricao()).isEqualTo("Wi-Fi");
        assertThat(categoriaMapper.toResponse(categoria).setorId()).isEqualTo(10L);
    }

    @Test
    void usuarioNaoRecebeRelacionamentoPorIdDoCliente() {
        Usuario usuario = usuarioMapper.toEntity(new TecnicoCadastroRequest(
                "Ana", "ana@ifrn.edu.br", "2026001", 10L, "Senha@123"));

        assertThat(usuario.getId()).isNull();
        assertThat(usuario.getSetor()).isNull();
        assertThat(usuario.getSenha()).isNull();
        usuario.setSenha("hash-bcrypt-nao-expor");
        assertThat(usuarioMapper.toResponse(usuario).setorId()).isNull();
        assertThat(usuarioMapper.toResponse(usuario).toString()).doesNotContain("hash-bcrypt-nao-expor");
    }

    @Test
    void atualizacaoDeTecnicoPreservaSenhaTipoEIdentidade() {
        Usuario usuario = new Usuario();
        usuario.setId(12L);
        usuario.setNome("Antes");
        usuario.setEmail("antes@ifrn.edu.br");
        usuario.setTipo(com.ifrn.calls.model.TipoUsuario.TECNICO);
        usuario.setSenha("hash-bcrypt");

        usuarioMapper.update(new TecnicoAtualizacaoRequest("Depois", "depois@ifrn.edu.br", null, 2L), usuario);

        assertThat(usuario.getNome()).isEqualTo("Depois");
        assertThat(usuario.getId()).isEqualTo(12L);
        assertThat(usuario.getTipo()).isEqualTo(com.ifrn.calls.model.TipoUsuario.TECNICO);
        assertThat(usuario.getSenha()).isEqualTo("hash-bcrypt");
    }

    @Test
    void chamadoAchataRelacionamentosEIgnoraCamposControladosPeloServidor() {
        Chamado chamado = chamadoMapper.toEntity(new ChamadoRequest(
                "Sem rede", "Laboratório sem conexão", "Lab 1", null, 20L));
        assertThat(chamado.getId()).isNull();
        assertThat(chamado.getTitulo()).isEqualTo("Sem rede");
        assertThat(chamado.getStatus()).isNull();
        assertThat(chamado.getSolicitante()).isNull();
        assertThat(chamado.getCategoria()).isNull();

        Setor setor = new Setor();
        setor.setId(10L);
        Categoria categoria = new Categoria();
        categoria.setId(20L);
        categoria.setSetor(setor);
        Usuario solicitante = new Usuario();
        solicitante.setId(1L);
        solicitante.setNome("Ana");
        chamado.setCategoria(categoria);
        chamado.setSolicitante(solicitante);
        chamado.setStatus(StatusChamado.ABERTO);

        Interacao interacao = interacaoMapper.toEntity(new InteracaoRequest("Verificando"));
        assertThat(interacao.getAutor()).isNull();
        assertThat(interacao.getTexto()).isEqualTo("Verificando");
        interacao.setAutor(solicitante);
        chamado.getInteracoes().add(interacao);

        var response = chamadoMapper.toResponseList(List.of(chamado)).getFirst();
        assertThat(response.setorId()).isEqualTo(10L);
        assertThat(response.categoriaId()).isEqualTo(20L);
        assertThat(response.solicitanteId()).isEqualTo(1L);
        assertThat(response.interacoes()).hasSize(1);
        assertThat(response.interacoes().getFirst().autorNome()).isEqualTo("Ana");
    }
}
