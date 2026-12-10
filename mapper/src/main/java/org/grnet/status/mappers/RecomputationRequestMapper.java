package org.grnet.status.mappers;

import org.grnet.status.dtos.recomputation.requests.CreateRecomputationRequest;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestAffectedItemsDto;
import org.grnet.status.dtos.recomputation.requests.CreateRecomputationRequestComment;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestCommentResponse;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestResponse;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestActivityDto;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestStatusResponse;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequest;
import org.grnet.status.entities.RecomputationRequest;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequestComment;
import org.grnet.status.entities.RecomputationRequestComment;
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


    List<RecomputationRequestAffectedItems> affectedItemDtosToEntities(
            List<RecomputationRequestAffectedItemsDto> dtos
    );

    RecomputationRequestResponse entityToResponse(
            RecomputationRequest entity
    );

    @Mapping(target = "statusDescription", source = "statusDescription")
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

    @Mapping(target = "requestId", source = "id")
    RecomputationRequestStatusResponse entityToStatusResponse(
            RecomputationRequest entity
    );

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recomputationRequest", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    RecomputationRequestComment requestToEntity(
            CreateRecomputationRequestComment dto);

//    @Mapping(target = "id", source = "id")
//    @Mapping(target = "comment", source = "comment")
//    @Mapping(target = "createdBy", source = "createdBy")
//    @Mapping(target = "createdAt", source = "createdAt")
//    @Mapping(target = "updatedBy", source = "updatedBy")
//    @Mapping(target = "updatedAt", source = "updatedAt")
//    RecomputationRequestCommentResponse commentToDTO(
//            RecomputationRequestComment entity
//    );

    RecomputationRequestCommentResponse commentToDTO(
            RecomputationRequestComment entity
    );

    List<RecomputationRequestCommentResponse> commentsToDTO(
            List<org.grnet.status.entities.RecomputationRequestComment> entities
    );

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recomputationRequest", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateCommentEntity(
            UpdateRecomputationRequestComment dto,
            @MappingTarget org.grnet.status.entities.RecomputationRequestComment entity
    );
}