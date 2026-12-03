package com.shubham.forgeops.maintenance.web.controller;

import com.shubham.forgeops.maintenance.application.dto.CreateWorkOrderCommand;
import com.shubham.forgeops.maintenance.application.dto.WorkOrderSearch;
import com.shubham.forgeops.maintenance.application.dto.WorkSubmissionCommand;
import com.shubham.forgeops.maintenance.application.dto.UpdateWorkOrderCommand;
import com.shubham.forgeops.maintenance.application.dto.PageResult;
import com.shubham.forgeops.maintenance.application.dto.PageSpec;
import com.shubham.forgeops.maintenance.application.port.in.*;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import com.shubham.forgeops.maintenance.web.dto.request.*;
import com.shubham.forgeops.maintenance.web.dto.response.HistoryResponse;
import com.shubham.forgeops.maintenance.web.dto.response.WorkOrderResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/maintenance")
public class MaintenanceController
{
    private final CreateWorkOrderUseCase create;
    private final AssignWorkOrderUseCase assign;
    private final UpdateWorkOrderUseCase update;
    private final StartWorkOrderUseCase start;
    private final SubmitWorkOrderUseCase submit;
    private final ReviewWorkOrderUseCase approve;
    private final ReturnWorkOrderUseCase returnForRework;
    private final CancelWorkOrderUseCase cancel;
    private final GetWorkOrderUseCase get;
    private final SearchWorkOrdersUseCase search;
    private final GetWorkOrderHistoryUseCase history;
    private final GetMaintenanceDashboardUseCase dashboard;
    private final GetTechnicianDashboardUseCase technicianDashboard;
    private final GetMachineOptionsUseCase machines;
    private final GetTechnicianOptionsUseCase technicians;
    private final GetMachineMaintenanceHistoryUseCase machineHistory;

    public MaintenanceController(CreateWorkOrderUseCase create, AssignWorkOrderUseCase assign,
            UpdateWorkOrderUseCase update,
            StartWorkOrderUseCase start, SubmitWorkOrderUseCase submit, ReviewWorkOrderUseCase approve,
            ReturnWorkOrderUseCase returnForRework, CancelWorkOrderUseCase cancel, GetWorkOrderUseCase get,
            SearchWorkOrdersUseCase search, GetWorkOrderHistoryUseCase history,
            GetMaintenanceDashboardUseCase dashboard, GetMachineOptionsUseCase machines,
            GetMachineMaintenanceHistoryUseCase machineHistory,
            GetTechnicianOptionsUseCase technicians,
            GetTechnicianDashboardUseCase technicianDashboard)
    {
        this.create=create; this.assign=assign; this.update=update; this.start=start; this.submit=submit; this.approve=approve;
        this.returnForRework=returnForRework; this.cancel=cancel; this.get=get; this.search=search;
        this.history=history; this.dashboard=dashboard; this.machines=machines; this.technicians=technicians;
        this.machineHistory=machineHistory;
        this.technicianDashboard = technicianDashboard;
    }

    @PostMapping("/work-orders")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public WorkOrderResponse create(@Valid @RequestBody CreateWorkOrderRequest request, @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(name="X-Correlation-ID", required=false) String correlationId)
    {
        var command = new CreateWorkOrderCommand(request.assetId(), request.type(), request.description(), request.priority(), request.scheduledDate());
        return WorkOrderResponse.from(create.execute(command, userId(jwt), displayName(jwt), correlation(correlationId)));
    }

    @GetMapping("/work-orders")
    @PreAuthorize("hasAnyRole('MAINTENANCE_MANAGER', 'TECHNICIAN')")
    public PageResult<WorkOrderResponse> workOrders(@AuthenticationPrincipal Jwt jwt, @RequestParam(required=false) WorkOrderStatus status,
            @RequestParam(required=false) UUID technicianId, @RequestParam(required=false) @Size(max=100) String query,
            @RequestParam(defaultValue="0") @Min(0) int page, @RequestParam(defaultValue="20") @Min(1) @Max(100) int size)
    {
        boolean manager = isManager(jwt);
        UUID selectedTechnician = manager ? technicianId : userId(jwt);
        return search.execute(new WorkOrderSearch(status, selectedTechnician, query,
                new PageSpec(page, size, "createdAt", false))).map(WorkOrderResponse::from);
    }

    @GetMapping("/work-orders/{id}")
    @PreAuthorize("hasAnyRole('MAINTENANCE_MANAGER', 'TECHNICIAN')")
    public WorkOrderResponse workOrder(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt)
    {
        return WorkOrderResponse.from(get.execute(id, userId(jwt), isManager(jwt)));
    }

    @PostMapping("/work-orders/{id}/assign")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public WorkOrderResponse assign(@PathVariable UUID id, @Valid @RequestBody AssignWorkOrderRequest request, @AuthenticationPrincipal Jwt jwt)
    {
        return WorkOrderResponse.from(assign.execute(id, request.technicianId(), userId(jwt), displayName(jwt)));
    }

    @PutMapping("/work-orders/{id}")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public WorkOrderResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateWorkOrderRequest request,
            @AuthenticationPrincipal Jwt jwt)
    {
        var command = new UpdateWorkOrderCommand(request.type(), request.description(), request.priority(), request.scheduledDate());
        return WorkOrderResponse.from(update.execute(id, command, userId(jwt), displayName(jwt)));
    }

    @PostMapping("/work-orders/{id}/start")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public WorkOrderResponse start(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(name="X-Correlation-ID", required=false) String correlationId)
    {
        return WorkOrderResponse.from(start.execute(id, userId(jwt), displayName(jwt), correlation(correlationId)));
    }

    @PostMapping("/work-orders/{id}/submit")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public WorkOrderResponse submit(@PathVariable UUID id, @Valid @RequestBody SubmitWorkOrderRequest request, @AuthenticationPrincipal Jwt jwt)
    {
        var command = new WorkSubmissionCommand(userId(jwt), displayName(jwt), request.workPerformed(),
                request.sparePartsUsed(), request.labourHours(), request.maintenanceCost(), request.notes());
        return WorkOrderResponse.from(submit.execute(id, command));
    }

    @PostMapping("/work-orders/{id}/approve")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public WorkOrderResponse approve(@PathVariable UUID id, @Valid @RequestBody ReviewWorkOrderRequest request,
            @AuthenticationPrincipal Jwt jwt, @RequestHeader(name="X-Correlation-ID", required=false) String correlationId)
    {
        return WorkOrderResponse.from(approve.execute(id, request.notes(), userId(jwt), displayName(jwt), correlation(correlationId)));
    }

    @PostMapping("/work-orders/{id}/return")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public WorkOrderResponse returnForRework(@PathVariable UUID id, @Valid @RequestBody ReturnWorkOrderRequest request, @AuthenticationPrincipal Jwt jwt)
    {
        return WorkOrderResponse.from(returnForRework.execute(id, request.explanation(), userId(jwt), displayName(jwt)));
    }

    @PostMapping("/work-orders/{id}/cancel")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public WorkOrderResponse cancel(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt)
    {
        return WorkOrderResponse.from(cancel.execute(id, userId(jwt), displayName(jwt)));
    }

    @GetMapping("/work-orders/{id}/history")
    @PreAuthorize("hasAnyRole('MAINTENANCE_MANAGER', 'TECHNICIAN')")
    public java.util.List<HistoryResponse> history(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt)
    {
        return history.execute(id, userId(jwt), isManager(jwt)).stream().map(HistoryResponse::from).toList();
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public Object dashboard()
    {
        return dashboard.execute();
    }

    @GetMapping("/technician/dashboard")
    @PreAuthorize("hasRole('TECHNICIAN')")
    public Object technicianDashboard(@AuthenticationPrincipal Jwt jwt)
    {
        return technicianDashboard.execute(userId(jwt));
    }

    @GetMapping("/reports/summary")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public Object reportSummary()
    {
        return dashboard.execute();
    }

    @GetMapping("/machines")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public Object machineOptions()
    {
        return machines.execute();
    }

    @GetMapping("/technicians")
    @PreAuthorize("hasRole('MAINTENANCE_MANAGER')")
    public Object technicianOptions()
    {
        return technicians.execute();
    }

    @GetMapping("/machines/{assetId}/history")
    @PreAuthorize("hasAnyRole('MAINTENANCE_MANAGER', 'TECHNICIAN')")
    public PageResult<WorkOrderResponse> machineHistory(@PathVariable UUID assetId,
            @RequestParam(defaultValue="0") @Min(0) int page, @RequestParam(defaultValue="20") @Min(1) @Max(100) int size)
    {
        return machineHistory.execute(assetId, new PageSpec(page, size, "completedAt", false)).map(WorkOrderResponse::from);
    }

    private static UUID userId(Jwt jwt)
    {
        return UUID.fromString(jwt.getSubject());
    }
    private static String displayName(Jwt jwt)
    {
        String name = jwt.getClaimAsString("displayName");
        return name == null || name.isBlank() ? jwt.getClaimAsString("email") : name;
    }
    private static boolean isManager(Jwt jwt)
    {
        return "MAINTENANCE_MANAGER".equals(jwt.getClaimAsString("role"));
    }
    private static String correlation(String value)
    {
        return value == null || value.isBlank() || value.length() > 120 ? UUID.randomUUID().toString() : value;
    }
}
