package com.ifrn.calls.mapper;

import com.ifrn.calls.api.request.ChamadoRequest;
import com.ifrn.calls.api.response.ChamadoResponse;
import com.ifrn.calls.model.Chamado;
import java.util.List;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = InteracaoMapper.class,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR,
        unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ChamadoMapper {
    @Mapping(target = "solicitanteId", source = "solicitante.id")
    @Mapping(target = "categoriaId", source = "categoria.id")
    @Mapping(target = "setorId", source = "categoria.setor.id")
    @Mapping(target = "tecnicoId", source = "tecnico.id")
    ChamadoResponse toResponse(Chamado chamado);

    List<ChamadoResponse> toResponseList(List<Chamado> chamados);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "versao", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dataAbertura", ignore = true)
    @Mapping(target = "dataFechamento", ignore = true)
    @Mapping(target = "solucao", ignore = true)
    @Mapping(target = "solicitante", ignore = true)
    @Mapping(target = "categoria", ignore = true)
    @Mapping(target = "tecnico", ignore = true)
    @Mapping(target = "interacoes", ignore = true)
    Chamado toEntity(ChamadoRequest request);
}
