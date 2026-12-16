package com.ifrn.calls.mapper;

import com.ifrn.calls.api.request.SetorRequest;
import com.ifrn.calls.api.request.SetorPatchRequest;
import com.ifrn.calls.api.response.SetorResponse;
import com.ifrn.calls.model.Setor;
import java.util.List;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SetorMapper {
    SetorResponse toResponse(Setor setor);

    List<SetorResponse> toResponseList(List<Setor> setores);

    @Mapping(target = "id", ignore = true)
    Setor toEntity(SetorRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void update(SetorRequest request, @MappingTarget Setor setor);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    void update(SetorPatchRequest request, @MappingTarget Setor setor);
}
