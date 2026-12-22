package org.grnet.status.services;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Status;
import jakarta.transaction.Synchronization;
import jakarta.transaction.TransactionSynchronizationRegistry;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.UriInfo;
import lombok.SneakyThrows;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.grnet.status.dtos.RecomputationRequestAttachmentDto;
import org.grnet.status.dtos.argo.web.api.ArgoCreateRecomputationDefinitionResponse;
import org.grnet.status.dtos.argo.web.api.RecomputationDefinitionResponse;
import org.grnet.status.dtos.pagination.PageLink;
import org.grnet.status.dtos.pagination.PageResource;
import org.grnet.status.dtos.profile.metric.ServiceMetrics;
import org.grnet.status.dtos.recomputation.definitions.AppliedStatusChangeDto;
import org.grnet.status.dtos.recomputation.definitions.ExcludeMetricDto;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionElement;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionRequestDto;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionStatusRequestDto;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionStatusResponseDto;
import org.grnet.status.dtos.recomputation.definitions.RecomputationDefinitionUpdateResponse;
import org.grnet.status.dtos.recomputation.requests.CreateRecomputationRequest;
import org.grnet.status.dtos.recomputation.requests.CreateRecomputationRequestComment;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestAffectedItemsDto;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestCommentResponse;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestResponse;
import org.grnet.status.dtos.recomputation.requests.RecomputationRequestStatusResponse;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequest;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequestComment;
import org.grnet.status.dtos.recomputation.requests.UpdateRecomputationRequestStatus;
import org.grnet.status.dtos.report.FullReportResponseDto;
import org.grnet.status.dtos.report.WebApiReportResponse;
import org.grnet.status.dtos.topology.EndpointTopologyDto;
import org.grnet.status.entities.RecomputationRequest;
import org.grnet.status.entities.RecomputationRequestAttachment;
import org.grnet.status.entities.RecomputationRequestComment;
import org.grnet.status.entities.RecomputationRequestReportActivity;
import org.grnet.status.enums.ArgoItemStatusEnum;
import org.grnet.status.enums.RecomputationRequestStatus;
import org.grnet.status.mappers.RecomputationRequestMapper;
import org.grnet.status.repositories.RecomputationRequestAttachmentRepository;
import org.grnet.status.repositories.RecomputationRequestCommentRepository;
import org.grnet.status.repositories.RecomputationRequestRepository;
import org.grnet.status.repositories.TenantRepository;
import org.grnet.status.services.clients.WebApiService;
import org.grnet.status.services.utils.ImageUploadUtil;
import org.jboss.logging.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Collectors;


/**
 * Service responsible for managing tenant's recomputation workflows,
 * including recomputation definitions, requests, comments and attachments.
 */
@ApplicationScoped
public class RecomputationService {

    private static final Logger LOG = Logger.getLogger(RecomputationService.class);

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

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

    @Inject
    RecomputationRequestAttachmentRepository recomputationRequestAttachmentRepository;

    @Inject
    ImageUploadUtil imageUploadUtil;

    @ConfigProperty(name = "base.upload.logo.dir")
    String baseUploadRecomputationAttachmentsDir;

    @ConfigProperty(name = "api.server.url")
    String apiServerUrl;
    @Inject
    TransactionSynchronizationRegistry transactionSynchronizationRegistry;

    /**
     * Creates a recomputation definition after validating that its report,
     * excluded groups, excluded metrics and applied status changes are valid.
     */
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

    /**
     * Updates an existing recomputation definition after validating its report
     * and all topology-related configuration values.
     */
    @Transactional
    public RecomputationDefinitionUpdateResponse updateRecomputationDefinition(String tenantId, String recomputationId, RecomputationDefinitionRequestDto request) {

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

        return webApiService.updateRecomputationDefinition(tenant.id, recomputationId, request);
    }

    /**
     * Retrieves recomputation definitions and applies sorting and pagination
     * before returning the requested page with navigation links.
     */
    @Transactional
    public PageResource<RecomputationDefinitionResponse> getRecomputationDefinitions(String tenantId, String date, String reportId, int page, int size, String sort, String order, UriInfo uriInfo) {

        var tenant = tenantRepository.findById(tenantId);

        String reportName = null;

        if (reportId != null && !reportId.isBlank()) {
            var report = reportService.fetchReportById(tenantId, reportId);
            reportName = report.info.name;
        }

        var recomputations = webApiService.getRecomputationDefinitions(tenant.id, date, reportName);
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

    /**
     * Retrieves a recomputation definition and enriches its response
     * with the ID of the recomputation request linked to it, if any.
     */
    @Transactional
    public RecomputationDefinitionResponse getRecomputationDefinitionById(String tenantId, String recomputationId) {

        var tenant = tenantRepository.findById(tenantId);
        var definition = webApiService.getRecomputationDefinitionById(tenant.id, recomputationId);
        var response = definition.getData();

        var request = recomputationRequestRepository.findByDefinitionId(response.getId());

        response.setRecomputationRequestId(request != null ? request.getId() : null);

        return response;
    }

    /**
     * Deletes a recomputation definition from the external Web API.
     */
    @Transactional
    public void deleteRecomputationDefinitionById(String tenantId, String recomputationId) {

        var tenant = tenantRepository.findById(tenantId);
        webApiService.deleteRecomputationDefinitionById(tenant.id, recomputationId);
    }

    /**
     * Retrieves the available metric, hostname, service and group combinations
     * for a report using its metric profile and topology endpoints.
     */
    @Transactional
    public List<RecomputationDefinitionElement> getRecomputationDefinitionElements(String tenantId, String reportId) {

        var report = reportService.fetchReportById(tenantId, reportId);

        var metricId = report.profiles.stream()
                .filter(p -> "metric".equals(p.type))
                .map(p -> p.id)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("No metric profile found for report: " + reportId));

        var metricProfile = webApiService.listSpecificMetricProfiles(tenantId, metricId);
        var topologyEndpoints = webApiService.listTopologyEndpointsByReport(tenantId, report.info.name);
        var services = metricProfile.getData().get(0).getServices();

        Map<String, List<String>> metricsByService = services.stream()
                .collect(Collectors.toMap(
                        ServiceMetrics::getService,
                        ServiceMetrics::getMetrics,
                        (existing, replacement) -> existing
                ));

        return topologyEndpoints.data.stream()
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
    }

    /**
     * Checks whether a topology element matches the supplied optional filters.
     * A null or blank filter value is treated as a wildcard.
     */
    private boolean matches(RecomputationDefinitionElement element, String metric, String hostname, String service, String group) {
        return matchesField(element.getMetric(), metric)
                && matchesField(element.getHostname(), hostname)
                && matchesField(element.getService(), service)
                && matchesField(element.getGroup(), group);
    }

    private boolean matchesField(String actual, String expected) {
        return expected == null || expected.isBlank() || expected.equals(actual);
    }

    /**
     * Validates that every requested status change refers to an existing
     * topology element and uses a supported ARGO item status.
     */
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
                    .anyMatch(element -> matches(element, change.getMetric(), change.getHostname(), change.getService(), change.getGroup()));

            if (!exists) {
                throw new BadRequestException("Element in Applied status change does not exist in report topology");
            }
        }
    }

    /**
     * Validates that every excluded metric combination exists in the report topology.
     */
    private void validateExcludeMetrics(List<ExcludeMetricDto> excludeMetrics, List<RecomputationDefinitionElement> elements) {

        if (excludeMetrics == null) {
            return;
        }

        for (var excluded : excludeMetrics) {
            boolean exists = elements.stream()
                    .anyMatch(element -> matches(element, excluded.getMetric(), excluded.getHostname(), excluded.getService(), excluded.getGroup()));

            if (!exists) {
                throw new BadRequestException(
                        "Element in Exclude metric does not exist in report topology: " + excluded
                );
            }
        }
    }

    /**
     * Validates that all excluded group names are present in the report topology.
     */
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

    /**
     * Builds a pagination link by replacing the page and size query parameters.
     */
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

    /**
     * Updates the status of a recomputation definition through the Web API.
     * Logs the failure and propagates the original exception if the update fails.
     */
    public RecomputationDefinitionStatusResponseDto updateRecomputationDefinitionStatus(String tenantId, String recomputationId, RecomputationDefinitionStatusRequestDto request) {

        try {
            var response = webApiService.updateRecomputationDefinitionStatus(tenantId, recomputationId, request);
            return response.getStatus();

        } catch (RuntimeException e) {
            LOG.errorf(e, "Failed to update status of recomputation definition %s", recomputationId);
            throw e;
        }
    }

    /**
     * Creates a recomputation request after validating its period, reports
     * and affected endpoints. Also records its initial status and attachments.
     */
    @Transactional
    public RecomputationRequestResponse createRecomputationRequest(String tenantId, CreateRecomputationRequest request, String createdBy) {

        if (request.getPeriodStart().isAfter(request.getPeriodEnd())) {
            throw new BadRequestException("Period start must be before period end");
        }

        var tenant = tenantRepository.findById(tenantId);

        if (tenant == null) {
            throw new NotFoundException("Tenant not found");
        }

        checkReports(tenantId, request.getReportIds());
        checkEndpoints(tenantId, request.getPeriodStart(), request.getAffectedItems());

        Instant now = Instant.now();

        RecomputationRequest issueReport = RecomputationRequestMapper.INSTANCE.requestToEntity(request);

        issueReport.setTenantId(tenant.id);
        issueReport.setStatus(RecomputationRequestStatus.SUBMITTED);
        issueReport.setCreatedBy(createdBy);
        issueReport.setCreatedAt(now);
        issueReport.setUpdatedBy(createdBy);
        issueReport.setUpdatedAt(now);

        // Record the initial SUBMITTED status in the request activity history.
        RecomputationRequestReportActivity activity = new RecomputationRequestReportActivity();
        activity.setRecomputationRequest(issueReport);
        activity.setNewStatus(RecomputationRequestStatus.SUBMITTED);
        activity.setChangedBy(createdBy);
        activity.setCreatedAt(now);

        issueReport.getActivities().add(activity);

        // Persist first so the request ID is available when constructing attachment storage paths.
        recomputationRequestRepository.persist(issueReport);
        recomputationRequestRepository.flush();

        handleRequestAttachments(request.getAttachments(), issueReport, createdBy);

        return RecomputationRequestMapper.INSTANCE.entityToResponse(issueReport, apiServerUrl);
    }

    /**
     * Retrieves a recomputation request belonging to the specified tenant.
     */
    @Transactional
    public RecomputationRequestResponse getRecomputationRequest(String tenantId, String reportId) {

        var report = recomputationRequestRepository.findByIdAndTenantId(reportId, tenantId);

        if (report == null) {
            throw new NotFoundException("Recomputation issue report not found");
        }

        return RecomputationRequestMapper.INSTANCE.entityToResponse(report, apiServerUrl);
    }

    /**
     * Validates that each requested service/hostname combination exists
     * in the tenant topology for the supplied scheduled date.
     */
    private void checkEndpoints(String id, Instant scheduledAt, List<RecomputationRequestAffectedItemsDto> serviceEndpoints) {

        var date = getScheduledDate(scheduledAt);
        var topology = topologyService.fetchEndpointTopologies(id, date);

        Map<String, Set<String>> topologyMap = topology.stream()
                .collect(Collectors.groupingBy(
                        EndpointTopologyDto::getHostname,
                        Collectors.mapping(EndpointTopologyDto::getService, Collectors.toSet())));

        Set<String> availableServices = topology.stream()
                .map(EndpointTopologyDto::getService)
                .collect(Collectors.toSet());

        List<RecomputationRequestAffectedItemsDto> missingEndpoints = serviceEndpoints.stream()
                .filter(request -> {
                    if (request.getService() == null) {
                        return true;
                    }

                    if (request.getHostname() == null) {
                        return !availableServices.contains(request.getService());
                    }

                    return !topologyMap.getOrDefault(request.getHostname(), Collections.emptySet())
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
                    "The following service/hostname combinations were not found in the topology: " + message);
        }
    }

    /**
     * Converts a scheduled timestamp to its UTC calendar date.
     */
    public String getScheduledDate(Instant scheduledAt) {

        if (scheduledAt == null) {
            return null;
        }

        return scheduledAt.atZone(ZoneOffset.UTC).format(DATE_FORMATTER);
    }

    /**
     * Retrieves recomputation requests for a tenant, applying the requested
     * date or period filters, search criteria, sorting and pagination.
     */
    @Transactional
    public PageResource<RecomputationRequestResponse> fetchRecomputationRequestsByPageAndSize(int page, int size, String tenantId, String date, String periodStart, String periodEnd, UriInfo uriInfo, String search, String sort, String order) {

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
                throw new BadRequestException("start_date must be before or equal to end_date.");
            }

            start = startLocal.atStartOfDay(ZoneOffset.UTC).toInstant();
            end = endLocal.plusDays(1).atStartOfDay(ZoneOffset.UTC).minusNanos(1).toInstant();
        }

        var tenant = tenantRepository.findById(tenantId);

        if (tenant == null) {
            throw new NotFoundException("Tenant not found");
        }

        var reports = recomputationRequestRepository.findByTenantPageAndSize(page, size, tenant.id, start, end, search, sort, order);

        return new PageResource<>(
                reports,
                reports.list().stream()
                        .map(report -> RecomputationRequestMapper.INSTANCE.entityToResponse(
                                report,
                                apiServerUrl
                        )).toList(),
                uriInfo
        );
    }

    /**
     * Deletes a recomputation request belonging to the specified tenant.
     */
    @Transactional
    public void deleteRecomputationRequest(String tenantId, String reportId){

        var report = recomputationRequestRepository.findByIdAndTenantId(reportId, tenantId);

        if (report == null) {
            throw new NotFoundException("Recomputation request not found");
        }

        // Delete request attachment files.
        for (var attachment : report.getAttachments()) {
            try {
                deleteAttachmentFile(attachment.getStoragePath());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        // Delete comment attachment files.
        for (var comment : report.getComments()) {
            for (var attachment : comment.getAttachments()) {
                try {
                    deleteAttachmentFile(attachment.getStoragePath());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
        }

        recomputationRequestRepository.delete(report);
    }
    /**
     * Updates a recomputation request after validating its period and affected
     * endpoints. Attachment changes are handled separately from the request mapper.
     */
    @SneakyThrows
    @Transactional
    public RecomputationRequestResponse updateRecomputationRequest(String tenantId, String reportId, UpdateRecomputationRequest request, String updatedBy) {

        if (request.getPeriodStart().isAfter(request.getPeriodEnd())) {
            throw new BadRequestException("Period start must be before period end");
        }

        var report = recomputationRequestRepository.findByIdAndTenantId(reportId, tenantId);

        if (report == null) {
            throw new NotFoundException("Recomputation request not found");
        }

        checkEndpoints(tenantId, request.getPeriodStart(), request.getAffectedItems());

        RecomputationRequestMapper.INSTANCE.updateEntity(request, report);

        updateRequestAttachments(request.getAttachments(), report, updatedBy);

        report.setUpdatedBy(updatedBy);
        report.setUpdatedAt(Instant.now());

        return RecomputationRequestMapper.INSTANCE.entityToResponse(report, apiServerUrl);
    }

    /**
     * Converts a date in yyyy-MM-dd format into the UTC start and end
     * instants of that calendar day.
     */
    private Instant[] convertDate(String date) {

        LocalDate localDate = LocalDate.parse(date, DATE_FORMATTER);

        Instant startDate = localDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant endDate = localDate.atTime(23, 59, 59).toInstant(ZoneOffset.UTC);

        return new Instant[]{startDate, endDate};
    }

    /**
     * Checks that all supplied report IDs belong to the specified tenant.
     */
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
                    "The following report IDs do not belong to tenant " + tenantId + ": " + invalidReportIds);
        }
    }

    /**
     * Retrieves reports from the Web API after ensuring that the tenant
     * has completed the required initialization.
     */
    private WebApiReportResponse fetchWebApiReports(String tenantId, Boolean publicReports, Boolean nodeReports) {

        webApiService.validateTenantInitialized(tenantId, "Reports");

        LOG.info("Fetching reports from ARGO Web API...");

        return webApiService.retrieveReportsWebApi(tenantId, publicReports, Boolean.FALSE.equals(publicReports), nodeReports);
    }

    /**
     * Changes the request status and records the transition, including
     * an optional description supplied with the status update.
     */
    @Transactional
    public RecomputationRequestStatusResponse updateStatus(String tenantId, String requestId, UpdateRecomputationRequestStatus updateRequest, String changedBy) {

        RecomputationRequest request = recomputationRequestRepository
                .find("id = ?1 and tenantId = ?2", requestId, tenantId)
                .firstResultOptional()
                .orElseThrow(() -> new NotFoundException("Recomputation request not found"));

        RecomputationRequestStatus previousStatus = request.getStatus();
        RecomputationRequestStatus newStatus = updateRequest.status();

        if (previousStatus == newStatus) {
            throw new BadRequestException("Recomputation request already has this status");
        }

        Instant now = Instant.now();

        request.setStatus(newStatus);
        request.setUpdatedBy(changedBy);
        request.setUpdatedAt(now);

        // Create an activity entry to preserve the request's status history.
        RecomputationRequestReportActivity activity = new RecomputationRequestReportActivity();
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

    /**
     * Adds a comment to a recomputation request and optionally uploads
     * attachments associated with that comment.
     */
    @Transactional
    public RecomputationRequestCommentResponse addComment(String tenantId, String requestId, CreateRecomputationRequestComment dto, String userId) {

        var request = recomputationRequestRepository.findByIdAndTenantId(requestId, tenantId);

        if (request == null) {
            throw new NotFoundException("Recomputation request not found");
        }

        var comment = RecomputationRequestMapper.INSTANCE.requestToEntity(dto);

        comment.setRecomputationRequest(request);
        comment.setCreatedBy(userId);
        comment.setCreatedAt(Instant.now());

        // Persist and flush first so the comment ID is available for attachment storage paths.
        recomputationRequestCommentRepository.persist(comment);
        recomputationRequestCommentRepository.flush();


        handleCommentAttachments(dto.getAttachments(), comment, userId);
        request.getComments().add(comment);

        return RecomputationRequestMapper.INSTANCE.commentToDTO(comment,apiServerUrl);
    }

    /**
     * Retrieves all comments associated with a recomputation request.
     */
    @Transactional
    public List<RecomputationRequestCommentResponse> getComments(String tenantId, String requestId) {

        var request = recomputationRequestRepository.findByIdAndTenantId(requestId, tenantId);

        if (request == null) {
            throw new NotFoundException("Recomputation request not found");
        }

        return RecomputationRequestMapper.INSTANCE.commentsToDTO(request.getComments(),apiServerUrl);
    }

    /**
     * Retrieves a specific comment after verifying that it belongs
     * to the specified request and tenant.
     */
    @Transactional
    public RecomputationRequestCommentResponse getComment(String tenantId, String requestId, String commentId) {

        var comment = recomputationRequestCommentRepository.findComment(tenantId, requestId, commentId);

        if (comment == null) {
            throw new NotFoundException("Comment not found");
        }

        return RecomputationRequestMapper.INSTANCE.commentToDTO(comment,apiServerUrl);
    }

    /**
     * Deletes a comment from its request. The relationship is removed
     * from the request's collection; entity removal depends on the mapping's
     * cascade and orphan-removal configuration.
     */
    @Transactional
    public void deleteComment(String tenantId, String requestId, String commentId){

        var comment = recomputationRequestCommentRepository.findComment(tenantId, requestId, commentId);

        if (comment == null) {
            throw new NotFoundException("Comment not found");
        }

        // Delete physical attachment files.
        for (var attachment : comment.getAttachments()) {
            try {
                deleteAttachmentFile(attachment.getStoragePath());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        comment.getRecomputationRequest().getComments().remove(comment);
        recomputationRequestCommentRepository.delete(comment);
    }
    /**
     * Updates a comment's text and attachment collection.
     * Existing attachment IDs are used to retain files; new entries are uploaded.
     */
    @Transactional
    public RecomputationRequestCommentResponse updateComment(String tenantId, String requestId, String commentId, UpdateRecomputationRequestComment dto, String userId) {

        var comment = recomputationRequestCommentRepository.findComment(tenantId, requestId, commentId);

        if (comment == null) {
            throw new NotFoundException("Comment not found");
        }

        RecomputationRequestMapper.INSTANCE.updateCommentEntity(dto, comment);

        try {
            updateCommentAttachments(dto.getAttachments(), comment, userId);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        comment.setUpdatedBy(userId);
        comment.setUpdatedAt(Instant.now());

        return RecomputationRequestMapper.INSTANCE.commentToDTO(comment,apiServerUrl);
    }

    /**
     * Links a recomputation definition to a request after verifying that
     * the definition exists and is not already linked to another request.
     */
    @Transactional
    public void linkDefinitionWithRequest(String tenantId, String definitionId, String requestId) {

        var request = recomputationRequestRepository.findByIdAndTenantId(requestId, tenantId);

        if (request == null) {
            throw new NotFoundException("Recomputation request not found");
        }

        // Verify that the definition exists in the external Web API.
        var definition = webApiService.getRecomputationDefinitionById(tenantId, definitionId);

        if (definition == null || definition.getData() == null) {
            throw new NotFoundException("Recomputation definition not found");
        }

        // A definition can be linked to only one request.
        var existingRequest = recomputationRequestRepository.findByDefinitionId(definitionId);

        if (existingRequest != null && !existingRequest.getId().equals(requestId)) {
            throw new BadRequestException("Recomputation definition is already linked to another request");
        }

        request.getRecomputationDefinitionIds().add(definitionId);
    }

    /**
     * Removes the link between a recomputation definition and a request.
     * The definition itself remains in the external Web API.
     */
    @Transactional
    public void unlinkDefinitionFromRequest(String tenantId, String definitionId, String requestId) {

        var request = recomputationRequestRepository.findByIdAndTenantId(requestId, tenantId);

        if (request == null) {
            throw new NotFoundException("Recomputation request not found");
        }

        // Verify that the definition still exists in the external Web API.
        try {
            webApiService.getRecomputationDefinitionById(tenantId, definitionId);
        } catch (NotFoundException e) {
            throw new NotFoundException("Recomputation definition not found in Web API");
        }

        boolean removed = request.getRecomputationDefinitionIds().remove(definitionId);

        if (!removed) {
            throw new NotFoundException("Recomputation definition is not linked to this request");
        }

        request.setUpdatedAt(Instant.now());
    }

    /**
     * Decodes and stores new attachments, creates their database records,
     * and delegates ownership assignment to the supplied callback.
     *
     * The storage directory is supplied by the request/comment-specific
     * wrapper so both attachment types use the same upload implementation.
     */
    private void handleAttachments(List<RecomputationRequestAttachmentDto> attachments, String uploadedBy, String storageDirectory, Consumer<RecomputationRequestAttachment> setOwner) {

        if (attachments == null || attachments.isEmpty()) {
            return;
        }

        for (var item : attachments) {
            String data = item.getData();

            if (data == null || !data.startsWith("data:") || !data.contains(";base64,")) {
                throw new BadRequestException("Invalid attachment format");
            }

            String contentType = data.substring(5, data.indexOf(';'));
            String fileId = UUID.randomUUID().toString();

            byte[] fileBytes;

            try {
                fileBytes = Base64.getDecoder().decode(data.substring(data.indexOf(',') + 1));
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid Base64 attachment");
            }

            String savedPath = imageUploadUtil.saveBase64File(
                    baseUploadRecomputationAttachmentsDir,
                    data,
                    fileId,
                    storageDirectory
            );

            RecomputationRequestAttachment attachment = new RecomputationRequestAttachment();
            attachment.setFileName(item.getFileName());
            attachment.setContentType(contentType);
            attachment.setFileSize((long) fileBytes.length);
            attachment.setStoragePath(savedPath);
            attachment.setUploadedBy(uploadedBy);
            attachment.setUploadedAt(Instant.now());

            // Assign the request or comment relationship before persisting the attachment.
            setOwner.accept(attachment);
            LOG.infof(
                    "fileName=%s, contentType=%s, fileSize=%s, storagePath=%s, uploadedBy=%s, uploadedAt=%s",
                    attachment.getFileName(),
                    attachment.getContentType(),
                    attachment.getFileSize(),
                    attachment.getStoragePath(),
                    attachment.getUploadedBy(),
                    attachment.getUploadedAt()
            );
            recomputationRequestAttachmentRepository.persist(attachment);
        }
    }

    /**
     * Uploads attachments belonging directly to a recomputation request.
     * Each file is stored under a request-specific directory.
     */
    private void handleRequestAttachments(List<RecomputationRequestAttachmentDto> attachments, RecomputationRequest request, String uploadedBy) {

        handleAttachments(
                attachments,
                uploadedBy,
                "/recomputation-requests/" + request.getId() + "/",
                attachment -> {
                    attachment.setRecomputationRequest(request);
                    request.getAttachments().add(attachment);
                }
        );
    }

    /**
     * Uploads attachments belonging to a comment.
     * Each file is stored under the parent request and comment directories.
     */
    private void handleCommentAttachments(List<RecomputationRequestAttachmentDto> attachments, RecomputationRequestComment comment, String uploadedBy) {

        handleAttachments(
                attachments,
                uploadedBy,
                "/recomputation-requests/" + comment.getRecomputationRequest().getId() + "/comments/" + comment.getId() + "/",
                attachment -> {
                    attachment.setComment(comment);
                    comment.getAttachments().add(attachment);
                }
        );
    }

    /**
     * Applies an attachment update to an existing collection.
     *
     * A null list leaves the collection unchanged. An empty list removes all
     * existing attachments. Entries with IDs retain existing files, while
     * entries without IDs are treated as new uploads.
     */
    private void updateAttachments(List<RecomputationRequestAttachmentDto> attachments, List<RecomputationRequestAttachment> existingAttachments, Consumer<List<RecomputationRequestAttachmentDto>> uploadNewAttachments) throws IOException {

        // Null means the caller does not want to modify attachments.
        if (attachments == null) {
            return;
        }

        Set<String> existingIds = existingAttachments.stream()
                .map(RecomputationRequestAttachment::getId)
                .collect(Collectors.toSet());

        Set<String> retainedIds = new HashSet<>();
        List<RecomputationRequestAttachmentDto> newAttachments = new ArrayList<>();

        // Validate attachment IDs and separate retained files from new uploads.
        for (var item : attachments) {
            if (item.getId() != null && !item.getId().isBlank()) {
                if (!existingIds.contains(item.getId())) {
                    throw new BadRequestException("Invalid attachment ID: " + item.getId());
                }

                retainedIds.add(item.getId());
            } else {
                if (item.getFileName() == null || item.getFileName().isBlank()
                        || item.getData() == null || item.getData().isBlank()) {
                    throw new BadRequestException("New attachments must include a filename and data");
                }

                newAttachments.add(item);
            }
        }

        // Remove existing attachments that were not included in the updated list.
        for (var attachment : new ArrayList<>(existingAttachments)) {
            if (!retainedIds.contains(attachment.getId())) {
                deleteAttachmentFile(attachment.getStoragePath());
                existingAttachments.remove(attachment);
                recomputationRequestAttachmentRepository.delete(attachment);
            }
        }

        // Upload all entries that do not have an existing attachment ID.
        uploadNewAttachments.accept(newAttachments);
    }

    /**
     * Updates the attachment collection belonging to a request.
     */
    private void updateRequestAttachments(List<RecomputationRequestAttachmentDto> attachments, RecomputationRequest request, String updatedBy) throws IOException {

        updateAttachments(
                attachments,
                request.getAttachments(),
                newAttachments -> handleRequestAttachments(newAttachments, request, updatedBy)
        );
    }

    /**
     * Updates the attachment collection belonging to a comment.
     */
    private void updateCommentAttachments(List<RecomputationRequestAttachmentDto> attachments, RecomputationRequestComment comment, String updatedBy) throws IOException {

        updateAttachments(
                attachments,
                comment.getAttachments(),
                newAttachments -> handleCommentAttachments(newAttachments, comment, updatedBy)
        );
    }

    /**
     * Deletes an attachment file from disk after validating that its resolved
     * path remains inside the configured attachment storage directory.
     */
    private void deleteAttachmentFile(String storagePath) throws IOException {

        String relativePath = storagePath;

        if (relativePath.startsWith(apiServerUrl)) {
            relativePath = relativePath.substring(apiServerUrl.length());
        }

        Path basePath = Paths.get(baseUploadRecomputationAttachmentsDir)
                .toAbsolutePath()
                .normalize();

        Path filePath = basePath.resolve(relativePath.replaceFirst("^/+", "")).normalize();

        // Prevent a stored path from escaping the configured upload directory.
        if (!filePath.startsWith(basePath)) {
            throw new BadRequestException("Invalid attachment path");
        }

        Files.deleteIfExists(filePath);
    }
}