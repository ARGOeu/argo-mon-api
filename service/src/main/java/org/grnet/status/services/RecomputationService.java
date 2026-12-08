package org.grnet.status.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.UriInfo;
import org.grnet.status.dtos.argo.web.api.ArgoCreateRecomputationDefinitionResponse;
import org.grnet.status.dtos.argo.web.api.RecomputationDefinitionResponse;
import org.grnet.status.dtos.pagination.PageLink;
import org.grnet.status.dtos.pagination.PageResource;
import org.grnet.status.dtos.profile.metric.ServiceMetrics;
import org.grnet.status.dtos.recomputation.definitions.AppliedStatusChangeDto;
import org.grnet.status.dtos.recomputation.definitions.ExcludeMetricDto;
import org.grnet.status.dtos.recomputation.requests.CreateRecomputationRequest;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionElement;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionRequestDto;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionStatusRequestDto;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionStatusResponseDto;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionUpdateResponse;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestAffectedItemsDto;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestCommentResponse;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestStatusResponse;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequest;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequestStatus;
import org.grnet.status.entities.RecomputationRequest;
import org.grnet.status.dtos.recomputation.requests.CreateRecomputationRequestComment;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequestComment;
import org.grnet.status.entities.RecomputationRequestReportActivity;
import org.grnet.status.enums.ArgoItemStatusEnum;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestResponse;
import org.grnet.status.dtos.report.FullReportResponseDto;
import org.grnet.status.dtos.report.WebApiReportResponse;
import org.grnet.status.dtos.topology.EndpointTopologyDto;
import org.grnet.status.enums.RecomputationRequestStatus;
import org.grnet.status.mappers.RecomputationRequestMapper;
import org.grnet.status.repositories.RecomputationRequestCommentRepository;
import org.grnet.status.repositories.RecomputationRequestRepository;
import org.grnet.status.repositories.TenantRepository;
import org.grnet.status.services.clients.WebApiService;
import org.jboss.logging.Logger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * Service responsible for managing tenant's recomputation workflows.
 */
@ApplicationScoped
public class RecomputationService {
    private static final Logger LOG = Logger.getLogger(RecomputationService.class);
    ;
    @Inject
    TenantRepository tenantRepository;
    @Inject
    WebApiService webApiService;

    @Inject
    TopologyService topologyService;

    @Inject
    ReportService reportService;
    @Inject
    RecomputationRequestRepository recomputationRequestRepository;

    @Inject
    RecomputationRequestCommentRepository recomputationRequestCommentRepository;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Transactional
    public ArgoCreateRecomputationDefinitionResponse createRecomputationDefinition(String tenantId, RecomputationDefinitionRequestDto request) {

        var tenant = tenantRepository.findById(tenantId);
        var reports = webApiService.retrieveReportsWebApi(tenantId, false, false, false);

        var report = reports.data.stream()
                .filter(r -> r.info.name.equals(request.getReport()))
                .findFirst()
                .orElseThrow(() -> new NotFoundException(
                        "Report '" + request.getReport() + "' not found in tenant's reports"));

        var elements = getRecomputationDefinitionElements(tenantId, report.id);
        validateExcludeGroups(request.getExclude(), elements);
        validateExcludeMetrics(request.getExcludeMetrics(), elements);
        validateAppliedStatusChanges(request.getAppliedStatusChanges(), elements);

        return webApiService.createRecomputationDefinition(tenant.id, request);
    }

    @Transactional
    public RecomputationDefinitionUpdateResponse updateRecomputationDefinition(String tenantId, String recomputationId, RecomputationDefinitionRequestDto request) {

        var tenant = tenantRepository.findById(tenantId);
        //var recomputation= webApiService.getRecomputationById(tenant.id, recomputationId);
        var reports = webApiService.retrieveReportsWebApi(tenantId, false, false, false);


        var report = reports.data.stream()
                .filter(r -> r.info.name.equals(request.getReport()))
                .findFirst()
                .orElseThrow(() -> new NotFoundException(
                        "Report '" + request.getReport() + "' not found in tenant's reports"));

        var elements = getRecomputationDefinitionElements(tenantId, report.id);
        validateExcludeGroups(request.getExclude(), elements);
        validateExcludeMetrics(request.getExcludeMetrics(), elements);
        validateAppliedStatusChanges(request.getAppliedStatusChanges(), elements);

        return webApiService.updateRecomputationDefinition(tenant.id, recomputationId, request);
    }

    @Transactional
    public PageResource<RecomputationDefinitionResponse> getRecomputationDefinitions(
            String tenantId,
            String date,
            String reportId,
            int page,
            int size,
            String sort,
            String order,
            UriInfo uriInfo) {

        var tenant = tenantRepository.findById(tenantId);

        String reportName = null;

        if (reportId != null && !reportId.isBlank()) {
            var report = reportService.fetchReportById(tenantId, reportId);
            reportName = report.info.name;
        }

        var recomputations = webApiService.getRecomputationDefinitions(
                tenant.id, date, reportName);

        var data = recomputations.getData();
        Comparator<RecomputationDefinitionResponse> comparator = switch (sort) {
            case "timestamp" -> Comparator.comparing(
                    RecomputationDefinitionResponse::getTimestamp,
                    Comparator.nullsLast(Comparator.naturalOrder()));

            case "start_time" -> Comparator.comparing(
                    RecomputationDefinitionResponse::getStartTime,
                    Comparator.nullsLast(Comparator.naturalOrder()));

            default -> throw new BadRequestException("Unsupported sort field: " + sort);
        };
        if ("DESC".equalsIgnoreCase(order)) {
            comparator = comparator.reversed();
        }

        data.sort(comparator);
        int totalElements = data.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        int fromIndex = Math.min(page * size, totalElements);
        int toIndex = Math.min(fromIndex + size, totalElements);

        var content = data.subList(fromIndex, toIndex);

        var pageResource = new PageResource<RecomputationDefinitionResponse>();
        pageResource.setContent(content);
        pageResource.setSizeOfPage(size);
        pageResource.setNumberOfPage(page);
        pageResource.setTotalElements(totalElements);
        pageResource.setTotalPages(totalPages);

        var links = new ArrayList<PageLink>();

        if (totalPages > 0 && page < totalPages) {
            links.add(buildPageLink(uriInfo, 1, size, "first"));
            links.add(buildPageLink(uriInfo, totalPages, size, "last"));
            links.add(buildPageLink(uriInfo, page + 1, size, "next"));
        }

        if (page > 1 && page <= totalPages) {
            links.add(buildPageLink(uriInfo, page - 1, size, "prev"));
        }

        if (page >= 1 && page <= totalPages) {
            links.add(buildPageLink(uriInfo, page, size, "self"));
        }

        pageResource.setLinks(links);

        return pageResource;
    }
    @Transactional
    public RecomputationDefinitionResponse getRecomputationDefinitionById(
            String tenantId,
            String recomputationId) {

        var tenant = tenantRepository.findById(tenantId);

        var definition = webApiService.getRecomputationDefinitionById(
                tenant.id, recomputationId
        );

        var response = definition.getData();

        var request = recomputationRequestRepository
                .findByDefinitionId(response.getId());

        response.setRecomputationRequestId(
                request != null ? request.getId() : null
        );

        return response;
    }

    @Transactional
    public void deleteRecomputationDefinitionById(String tenantId, String recomputationId) {

        var tenant = tenantRepository.findById(tenantId);

        webApiService.deleteRecomputationDefinitionById(tenant.id, recomputationId);
    }

    @Transactional
    public List<RecomputationDefinitionElement> getRecomputationDefinitionElements(String tenantId, String reportId) {

        var tenant = tenantRepository.findById(tenantId);
        var report = reportService.fetchReportById(tenantId, reportId);

        var metricId = report.profiles.stream()
                .filter(p -> "metric".equals(p.type))
                .map(p -> p.id)
                .findFirst()
                .orElseThrow(() -> new NotFoundException(
                        "No metric profile found for report: " + reportId
                ));

        var metricProfile = webApiService.listSpecificMetricProfiles(tenantId, metricId);
        //  var topologyGroups = webApiService.listTopologyGroupsByReport(tenantId,report.info.name);
        var topologyEndpoints = webApiService.listTopologyEndpointsByReport(tenantId, report.info.name);

        var services = metricProfile.getData().get(0).getServices();

        Map<String, List<String>> metricsByService = services.stream()
                .collect(Collectors.toMap(
                        ServiceMetrics::getService,
                        ServiceMetrics::getMetrics,
                        (existing, replacement) -> existing
                ));

        List<RecomputationDefinitionElement> recomputationElements = topologyEndpoints.data.stream()
                .flatMap(endpoint -> metricsByService
                        .getOrDefault(endpoint.getService(), List.of())
                        .stream()
                        .map(metric -> new RecomputationDefinitionElement(
                                metric,
                                endpoint.getHostname(),
                                endpoint.getService(),
                                endpoint.getGroup()
                        )))
                .distinct()
                .toList();

        return recomputationElements;
    }

    private boolean matches(
            RecomputationDefinitionElement element,
            String metric,
            String hostname,
            String service,
            String group
    ) {
        return matchesField(element.getMetric(), metric)
                && matchesField(element.getHostname(), hostname)
                && matchesField(element.getService(), service)
                && matchesField(element.getGroup(), group);
    }

    private boolean matchesField(String actual, String expected) {
        return expected == null || expected.isBlank() || expected.equals(actual);
    }

    private void validateAppliedStatusChanges(List<AppliedStatusChangeDto> statusChanges, List<RecomputationDefinitionElement> elements) {
        if (statusChanges == null) {
            return;
        }

        for (var change : statusChanges) {
            if (!ArgoItemStatusEnum.isValid(change.getState())) {
                throw new BadRequestException(
                        "Invalid status '" + change.getState() +
                                "'. Allowed values: " + Arrays.toString(ArgoItemStatusEnum.values())
                );
            }

            boolean exists = elements.stream()
                    .anyMatch(element -> matches(
                            element,
                            change.getMetric(),
                            change.getHostname(),
                            change.getService(),
                            change.getGroup()
                    ));

            if (!exists) {
                throw new BadRequestException(
                        "Element in Applied status change does not exist in report topology"
                );
            }
        }
    }

    private void validateExcludeMetrics(List<ExcludeMetricDto> excludeMetrics, List<RecomputationDefinitionElement> elements) {
        if (excludeMetrics == null) {
            return;
        }

        for (var excluded : excludeMetrics) {
            boolean exists = elements.stream().anyMatch(element -> matches(element, excluded.getMetric(), excluded.getHostname(), excluded.getService(), excluded.getGroup()));

            if (!exists) {
                throw new BadRequestException(
                        "Element in Exclude metric does not exist in report topology: " + excluded.toString()
                );
            }
        }
    }

    private void validateExcludeGroups(List<String> exclude, List<RecomputationDefinitionElement> elements) {
        if (exclude == null) {
            return;
        }

        var availableGroups = elements.stream()
                .map(RecomputationDefinitionElement::getGroup)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        for (var group : exclude) {
            if (!availableGroups.contains(group)) {
                throw new BadRequestException("Invalid group in exclude: '" + group + "'");
            }
        }
    }

    private PageLink buildPageLink(UriInfo uriInfo, int page, int size, String rel) {
        return PageLink.builder()
                .href(uriInfo.getRequestUriBuilder()
                        .replaceQueryParam("page", page)
                        .replaceQueryParam("size", size)
                        .build()
                        .toString())
                .rel(rel)
                .build();
    }
    public RecomputationDefinitionStatusResponseDto updateRecomputationDefinitionStatus(
            String tenantId,
            String recomputationId,
            RecomputationDefinitionStatusRequestDto request) {

        try {
            var response = webApiService.updateRecomputationDefinitionStatus(tenantId,recomputationId,request);

            return response.getStatus();

        } catch (RuntimeException e) {
            LOG.errorf(e, "Failed to update status of recomputation definition %s", recomputationId);
            throw e;
        }
    }

    @Transactional
    public RecomputationRequestResponse createRecomputationRequest(
            String tenantId,
            CreateRecomputationRequest request,
            String createdBy) {

        if (request.getPeriodStart().isAfter(request.getPeriodEnd())) {
            throw new BadRequestException("Period start must be before period end");
        }

        var tenant = tenantRepository.findById(tenantId);

        if (tenant == null) {
            throw new NotFoundException("Tenant not found");
        }
        checkReports(tenantId,request.getReportIds());
        checkEndpoints(tenantId, request.getPeriodStart(), request.getAffectedItems());

        Instant now = Instant.now();
        RecomputationRequest issueReport =
                RecomputationRequestMapper.INSTANCE.requestToEntity(request);

        issueReport.setTenantId(tenant.id);
        issueReport.setStatus(RecomputationRequestStatus.SUBMITTED);

        issueReport.setCreatedBy(createdBy);
        issueReport.setCreatedAt(now);
        issueReport.setUpdatedBy(createdBy);
        issueReport.setUpdatedAt(now);

        // Record the initial status
        RecomputationRequestReportActivity activity =
                new RecomputationRequestReportActivity();
        activity.setRecomputationRequest(issueReport);
        activity.setNewStatus(RecomputationRequestStatus.SUBMITTED);
        activity.setChangedBy(createdBy);
        activity.setCreatedAt(now);

        issueReport.getActivities().add(activity);

        recomputationRequestRepository.persist(issueReport);
        return RecomputationRequestMapper.INSTANCE.entityToResponse(issueReport);

    }

    @Transactional
    public RecomputationRequestResponse getRecomputationRequest(
            String tenantId,
            String reportId) {

        var report = recomputationRequestRepository.findByIdAndTenantId(reportId, tenantId);

        if (report == null) {
            throw new NotFoundException("Recomputation issue report not found");
        }

        return RecomputationRequestMapper.INSTANCE.entityToResponse(report);
    }

    private void checkEndpoints(
            String id,
            Instant scheduledAt,
            List<RecomputationRequestAffectedItemsDto> serviceEndpoints) {

        var date = getScheduledDate(scheduledAt);
        var topology = topologyService.fetchEndpointTopologies(id, date);

        Map<String, Set<String>> topologyMap = topology.stream()
                .collect(Collectors.groupingBy(
                        EndpointTopologyDto::getHostname,
                        Collectors.mapping(
                                EndpointTopologyDto::getService,
                                Collectors.toSet())));

        Set<String> availableServices = topology.stream()
                .map(EndpointTopologyDto::getService)
                .collect(Collectors.toSet());

        List<RecomputationRequestAffectedItemsDto> missingEndpoints =
                serviceEndpoints.stream()
                        .filter(request -> {
                            if (request.getService() == null) {
                                return true;
                            }

                            if (request.getHostname() == null) {
                                return !availableServices.contains(request.getService());
                            }

                            return !topologyMap
                                    .getOrDefault(request.getHostname(), Collections.emptySet())
                                    .contains(request.getService());
                        })
                        .toList();

        if (!missingEndpoints.isEmpty()) {
            String message = missingEndpoints.stream()
                    .map(e -> String.format(
                            "{\"service\":\"%s\",\"hostname\":\"%s\"}",
                            e.getService(),
                            e.getHostname()))
                    .collect(Collectors.joining(", ", "[", "]"));

            throw new NotFoundException(
                    "The following service/hostname combinations were not found in the topology: "
                            + message);
        }
    }
    public String getScheduledDate(Instant scheduledAt) {
        if (scheduledAt == null) {
            return null;
        }
        return scheduledAt.atZone(ZoneOffset.UTC)
                .format(DATE_FORMATTER);
    }

    @Transactional
    public PageResource<RecomputationRequestResponse> fetchRecomputationRequestsByPageAndSize(
            int page,
            int size,
            String tenantId,
            String date,
            String periodStart,
            String periodEnd,
            UriInfo uriInfo,
            String search,
            String sort,
            String order) {

        Instant start = null;
        Instant end = null;

        if (date != null && !date.isBlank()) {
            Instant[] timestamps = convertDate(date);
            start = timestamps[0];
            end = timestamps[1];

        } else if (periodStart != null && periodEnd != null) {
            LocalDate startLocal = LocalDate.parse(periodStart);
            LocalDate endLocal = LocalDate.parse(periodEnd);

            if (startLocal.isAfter(endLocal)) {
                throw new BadRequestException(
                        "start_date must be before or equal to end_date.");
            }

            start = startLocal.atStartOfDay(ZoneOffset.UTC).toInstant();
            end = endLocal.plusDays(1)
                    .atStartOfDay(ZoneOffset.UTC)
                    .minusNanos(1)
                    .toInstant();
        }

        var tenant = tenantRepository.findById(tenantId);
        if (tenant == null) throw new NotFoundException("Tenant not found");

        var reports = recomputationRequestRepository.findByTenantPageAndSize(
                page,
                size,
                tenant.id,
                start,
                end,
                search,
                sort,
                order
        );

        return new PageResource<>(
                reports,
                reports.list().stream()
                        .map(RecomputationRequestMapper.INSTANCE::entityToResponse)
                        .toList(),
                uriInfo
        );
    }

    @Transactional
    public void deleteRecomputationRequest(String tenantId, String reportId) {
        var report = recomputationRequestRepository.findByIdAndTenantId(reportId, tenantId);
        if (report == null) throw new NotFoundException("Recomputation request not found");

        recomputationRequestRepository.delete(report);
    }

    @Transactional
    public RecomputationRequestResponse updateRecomputationRequest(
            String tenantId,
            String reportId,
            UpdateRecomputationRequest request,
            String updatedBy) {

        if (request.getPeriodStart().isAfter(request.getPeriodEnd())) {
            throw new BadRequestException("Period start must be before period end");
        }

        var report = recomputationRequestRepository.findByIdAndTenantId(reportId, tenantId);
        if (report == null) throw new NotFoundException("Recomputation request not found");

        checkEndpoints(tenantId, request.getPeriodStart(), request.getAffectedItems());

        RecomputationRequestMapper.INSTANCE.updateEntity(request, report);

        report.setUpdatedBy(updatedBy);
        report.setUpdatedAt(Instant.now());

        return RecomputationRequestMapper.INSTANCE.entityToResponse(report);
    }
    /**
     * Converts a date provided by the API (dd-MM-yyyy) into a UTC time range.
     * <p>
     * Example:
     * Input: 08-07-2027
     * <p>
     * Output:
     * Start: 2027-07-08T00:00:00Z
     * End: 2027-07-08T23:59:59Z
     * <p>
     * This ensures that filtering is independent of the server timezone.
     */
    private Instant[] convertDate(String date) {

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate localDate = LocalDate.parse(date, formatter);

        Instant startDate = localDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        Instant endDate = localDate
                .atTime(23, 59, 59)
                .toInstant(ZoneOffset.UTC);

        return new Instant[]{startDate, endDate};
    }
    private void checkReports(String tenantId, List<String> requestedReportIds) {

        var reports = fetchWebApiReports(tenantId, null, null);

        Set<String> tenantReportIds = reports.data.stream()
                .map(FullReportResponseDto::getId)
                .collect(Collectors.toSet());

        List<String> invalidReportIds = requestedReportIds.stream()
                .filter(reportId -> !tenantReportIds.contains(reportId))
                .toList();

        if (!invalidReportIds.isEmpty()) {
            throw new BadRequestException(
                    "The following report IDs do not belong to tenant "
                            + tenantId + ": " + invalidReportIds);
        }
    }
    private WebApiReportResponse fetchWebApiReports(String tenantId, Boolean publicReports, Boolean nodeReports) {

        webApiService.validateTenantInitialized(tenantId, "Reports");

        LOG.info("Fetching reports from ARGO Web API...");

        return webApiService.retrieveReportsWebApi(tenantId, publicReports, Boolean.FALSE.equals(publicReports), nodeReports);
    }

    @Transactional
    public RecomputationRequestStatusResponse updateStatus(
            String tenantId,
            String requestId,
            UpdateRecomputationRequestStatus updateRequest,
            String changedBy) {

        RecomputationRequest request = recomputationRequestRepository
                .find("id = ?1 and tenantId = ?2", requestId, tenantId)
                .firstResultOptional()
                .orElseThrow(() -> new NotFoundException(
                        "Recomputation request not found"
                ));

        RecomputationRequestStatus previousStatus = request.getStatus();
        RecomputationRequestStatus newStatus = updateRequest.status();

        if (previousStatus == newStatus) {
            throw new BadRequestException(
                    "Recomputation request already has this status"
            );
        }

        Instant now = Instant.now();

        request.setStatus(newStatus);
        request.setUpdatedBy(changedBy);
        request.setUpdatedAt(now);

        RecomputationRequestReportActivity activity =
                new RecomputationRequestReportActivity();

        activity.setRecomputationRequest(request);
        activity.setPreviousStatus(previousStatus);
        activity.setNewStatus(newStatus);
        activity.setChangedBy(changedBy);
        activity.setCreatedAt(now);
        activity.setStatusDescription(
                updateRequest.comment() == null || updateRequest.comment().isBlank()
                        ? null
                        : updateRequest.comment().trim()
        );

        request.getActivities().add(activity);

        return RecomputationRequestMapper.INSTANCE.entityToStatusResponse(request);
    }

    @Transactional
    public RecomputationRequestCommentResponse addComment(
            String tenantId, String requestId,
            CreateRecomputationRequestComment dto, String userId) {

        var request = recomputationRequestRepository.findByIdAndTenantId(requestId, tenantId);
        if (request == null) {
            throw new NotFoundException("Recomputation request not found");
        }

        var comment = RecomputationRequestMapper.INSTANCE.requestToEntity(dto);
        comment.setRecomputationRequest(request);
        comment.setCreatedBy(userId);
        comment.setCreatedAt(Instant.now());

        recomputationRequestCommentRepository.persist(comment);

        request.getComments().add(comment);

        return RecomputationRequestMapper.INSTANCE.commentToDTO(comment);
    }

    @Transactional
    public List<RecomputationRequestCommentResponse> getComments(String tenantId, String requestId) {

        var request = recomputationRequestRepository.findByIdAndTenantId(requestId, tenantId);
        if (request == null) throw new NotFoundException("Recomputation request not found");

        return RecomputationRequestMapper.INSTANCE.commentsToDTO(request.getComments());
    }
    @Transactional
    public RecomputationRequestCommentResponse getComment(
            String tenantId, String requestId, String commentId) {

        var comment = recomputationRequestCommentRepository.findComment(tenantId, requestId, commentId);
        if (comment == null) throw new NotFoundException("Comment not found");

        return RecomputationRequestMapper.INSTANCE.commentToDTO(comment);
    }

    @Transactional
    public void deleteComment(String tenantId, String requestId, String commentId) {

        var comment = recomputationRequestCommentRepository.findComment(tenantId, requestId, commentId);
        if (comment == null) throw new NotFoundException("Comment not found");

        comment.getRecomputationRequest().getComments().remove(comment);
    }
    @Transactional
    public RecomputationRequestCommentResponse updateComment(
            String tenantId, String requestId, String commentId,
            UpdateRecomputationRequestComment dto, String userId) {

        var comment = recomputationRequestCommentRepository.findComment(tenantId, requestId, commentId);
        if (comment == null) throw new NotFoundException("Comment not found");

        RecomputationRequestMapper.INSTANCE.updateCommentEntity(dto, comment);
        comment.setUpdatedBy(userId);
        comment.setUpdatedAt(Instant.now());

        return RecomputationRequestMapper.INSTANCE.commentToDTO(comment);
    }
    @Transactional
    public void linkDefinitionWithRequest(
            String tenantId, String definitionId, String requestId) {

        var request = recomputationRequestRepository
                .findByIdAndTenantId(requestId, tenantId);

        if (request == null) {
            throw new NotFoundException("Recomputation request not found");
        }

        // Verify that the definition exists in the external Web API
        var definition = webApiService.getRecomputationDefinitionById(
                tenantId, definitionId
        );

        if (definition == null || definition.getData() == null) {
            throw new NotFoundException("Recomputation definition not found");
        }

        // Check whether the definition is already linked to another request
        var existingRequest = recomputationRequestRepository
                .findByDefinitionId(definitionId);

        if (existingRequest != null &&
                !existingRequest.getId().equals(requestId)) {
            throw new BadRequestException(
                    "Recomputation definition is already linked to another request"
            );
        }

        request.getRecomputationDefinitionIds().add(definitionId);
    }

    @Transactional
    public void unlinkDefinitionFromRequest( String tenantId,  String definitionId,String requestId) {

        var request = recomputationRequestRepository
                .findByIdAndTenantId(requestId, tenantId);

        if (request == null) {
            throw new NotFoundException("Recomputation request not found");
        }

        try {
            webApiService.getRecomputationDefinitionById(tenantId, definitionId);
        } catch (NotFoundException e) {
            throw new NotFoundException(
                    "Recomputation definition not found in Web API");
        }
        boolean removed = request.getRecomputationDefinitionIds()
                .remove(definitionId);

        if (!removed) {
            throw new NotFoundException(
                    "Recomputation definition is not linked to this request");
        }

        request.setUpdatedAt(Instant.now());
    }
}
