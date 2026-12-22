package org.grnet.status.mappers;

import org.grnet.status.dtos.recomputation.requests.CreateRecomputationRequest;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestAffectedItemsDto;
import org.grnet.status.dtos.recomputation.requests.CreateRecomputationRequestComment;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestAttachmentResponse;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestCommentResponse;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestResponse;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestActivityDto;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestStatusResponse;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequest;
import org.grnet.status.entities.RecomputationRequest;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequestComment;
import org.grnet.status.entities.RecomputationRequestAttachment;
import org.grnet.status.entities.RecomputationRequestComment;
import org.grnet.status.entities.RecomputationRequestReportActivity;
import org.grnet.status.entities.RecomputationRequestAffectedItems;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

import java.util.List;

import org.mapstruct.Named;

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
    @Mapping(target = "attachments", ignore = true)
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
    @Mapping(target = "attachments", ignore = true)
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
    @Mapping(target = "attachments", ignore = true)
    RecomputationRequestComment requestToEntity(
            CreateRecomputationRequestComment dto);

    @Mapping(target = "attachments", source = "attachments")
    RecomputationRequestCommentResponse commentToDTO(
            RecomputationRequestComment entity,
            @Context String apiServerUrl
    );

    List<RecomputationRequestCommentResponse> commentsToDTO(
            List<RecomputationRequestComment> entities,
            @Context String apiServerUrl
    );

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "recomputationRequest", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "attachments", ignore = true)
    void updateCommentEntity(
            UpdateRecomputationRequestComment dto,
            @MappingTarget org.grnet.status.entities.RecomputationRequestComment entity
    );

    @Mapping(target = "attachments", source = "attachments")
    RecomputationRequestResponse entityToResponse(
            RecomputationRequest entity,
            @Context String apiServerUrl
    );

    @Mapping(
            target = "url",
            expression = "java(apiServerUrl + \"/logos\" + entity.getStoragePath())"
    )
    RecomputationRequestAttachmentResponse attachmentToDTO(
            RecomputationRequestAttachment entity,
            @Context String apiServerUrl
    );

}