package com.ifrn.calls;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ifrn.calls.controller.CategoriaController;
import com.ifrn.calls.controller.SetorController;
import com.ifrn.calls.exception.ApiExceptionHandler;
import com.ifrn.calls.model.Categoria;
import com.ifrn.calls.service.CategoriaService;
import com.ifrn.calls.service.SetorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.core.TypeInformation;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

class ApiExceptionHandlerTest {
    private SetorService setores;
    private CategoriaService categorias;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        setores = mock(SetorService.class);
        categorias = mock(CategoriaService.class);
        mvc = MockMvcBuilders.standaloneSetup(new SetorController(setores),
                        new CategoriaController(categorias))
                .setControllerAdvice(new ApiExceptionHandler())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void ordenacaoComCampoInexistenteRetorna400() throws Exception {
        when(categorias.findCategorias(isNull(), isNull(), any(Pageable.class)))
                .thenThrow(new PropertyReferenceException("inexistente",
                        TypeInformation.of(Categoria.class), List.of()));

        mvc.perform(get("/categorias").param("sort", "inexistente"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Campo de ordenação inválido: inexistente"))
                .andExpect(jsonPath("$.caminho").value("/categorias"));
    }

    @Test
    void conflitoDoBancoRetorna409SemDetalhesInternos() throws Exception {
        when(setores.saveSetor(any(), isNull()))
                .thenThrow(new DataIntegrityViolationException("violates unique constraint setores_sigla_key"));

        mvc.perform(post("/setores").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Setor Teste\",\"sigla\":\"TESTE\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value("Conflito de integridade dos dados"));
    }

    @Test
    void metodoIncorretoRetorna405ComAllow() throws Exception {
        mvc.perform(put("/setores").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists("Allow"))
                .andExpect(jsonPath("$.mensagem").value("Método HTTP não permitido para esta rota"));
    }

    @Test
    void tipoDeConteudoIncorretoRetorna415() throws Exception {
        mvc.perform(post("/setores").contentType(MediaType.TEXT_PLAIN).content("nome=teste"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.mensagem").value("Tipo de conteúdo não suportado"));
    }

    @Test
    void idInvalidoRetorna400SemDetalheTecnico() throws Exception {
        mvc.perform(get("/setores/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Parâmetro inválido: id"));
    }

    @Test
    void rotaInexistenteRetorna404NoFormatoDaApi() {
        var request = new MockHttpServletRequest("GET", "/rota-inexistente");
        var exception = new NoResourceFoundException(HttpMethod.GET, "/rota-inexistente", "Rota inexistente");

        var response = new ApiExceptionHandler().routeNotFound(exception, request);

        org.assertj.core.api.Assertions.assertThat(response.getStatusCode().value()).isEqualTo(404);
        org.assertj.core.api.Assertions.assertThat(response.getBody().mensagem()).isEqualTo("Rota não encontrada");
        org.assertj.core.api.Assertions.assertThat(response.getBody().caminho()).isEqualTo("/rota-inexistente");
    }

    @Test
    void formatoDeRespostaNaoDisponivelRetorna406() throws Exception {
        when(setores.findSetores(isNull(), any(Pageable.class))).thenReturn(Page.empty());

        mvc.perform(get("/setores").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isNotAcceptable())
                .andExpect(jsonPath("$.mensagem").value("Formato de resposta não disponível"));
    }
}
