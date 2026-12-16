package com.ifrn.calls.mapper;

import com.ifrn.calls.api.request.RegistroRequest;
import com.ifrn.calls.api.request.TecnicoCadastroRequest;
import com.ifrn.calls.api.request.TecnicoAtualizacaoRequest;
import com.ifrn.calls.api.response.UsuarioResponse;
import com.ifrn.calls.model.Usuario;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UsuarioMapper {
    @Mapping(target = "setorId", source = "setor.id")
    UsuarioResponse toResponse(Usuario usuario);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nome", source = "nome")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "matricula", source = "matricula")
    Usuario toEntity(RegistroRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nome", source = "nome")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "matricula", source = "matricula")
    Usuario toEntity(TecnicoCadastroRequest request);

    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "nome", source = "nome")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "matricula", source = "matricula")
    void update(TecnicoAtualizacaoRequest request, @MappingTarget Usuario usuario);

}
