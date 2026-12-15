package org.grnet.status.mappers;

import org.grnet.status.dtos.recomputations.CreateRecomputationRequest;
import org.grnet.status.dtos.recomputations.RecomputationRequestAffectedItemsDto;
import org.grnet.status.dtos.recomputations.RecomputationRequestComment;
import org.grnet.status.dtos.recomputations.RecomputationRequestResponse;
import org.grnet.status.dtos.recomputations.RecomputationRequestActivityDto;
import org.grnet.status.dtos.recomputations.UpdateRecomputationRequest;
import org.grnet.status.entities.RecomputationRequest;
import org.grnet.status.entities.RecomputationRequestReportActivity;
import org.grnet.status.entities.RecomputationRequestAffectedItems;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface RecomputationRequestMapper {

    RecomputationRequestMapper INSTANCE =
            Mappers.getMapper(RecomputationRequestMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "activities", ignore = true)
    RecomputationRequest requestToEntity(
            CreateRecomputationRequest request
    );

    RecomputationRequest entityToDTO(RecomputationRequest entity);

    RecomputationRequestAffectedItems affectedItemDtoToEntity(
            RecomputationRequestAffectedItemsDto dto
    );

    RecomputationRequestAffectedItemsDto affectedItemToDTO(
            RecomputationRequestAffectedItems entity
    );

    RecomputationRequestComment commentToDTO(
            RecomputationRequestComment entity
    );


    List<RecomputationRequestAffectedItems> affectedItemDtosToEntities(
            List<RecomputationRequestAffectedItemsDto> dtos
    );

    RecomputationRequestResponse entityToResponse(
            RecomputationRequest entity
    );

    RecomputationRequestActivityDto activityToDTO(
            RecomputationRequestReportActivity entity
    );
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tenantId", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "comments", ignore = true)
    @Mapping(target = "activities", ignore = true)
    void updateEntity(
            UpdateRecomputationRequest request,
            @MappingTarget RecomputationRequest entity);
}