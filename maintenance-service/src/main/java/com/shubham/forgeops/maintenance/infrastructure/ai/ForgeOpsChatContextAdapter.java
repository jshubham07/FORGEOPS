package com.shubham.forgeops.maintenance.infrastructure.ai;

import com.shubham.forgeops.maintenance.application.dto.ChatRole;
import com.shubham.forgeops.maintenance.application.dto.ChatTurn;
import com.shubham.forgeops.maintenance.application.dto.PageResult;
import com.shubham.forgeops.maintenance.application.dto.PageSpec;
import com.shubham.forgeops.maintenance.application.dto.WorkOrderSearch;
import com.shubham.forgeops.maintenance.application.port.out.ForgeOpsChatContextPort;
import com.shubham.forgeops.maintenance.application.port.out.MaintenanceRepositoryPort;
import com.shubham.forgeops.maintenance.application.port.out.ReferenceRepositoryPort;
import com.shubham.forgeops.maintenance.domain.model.MachineReference;
import com.shubham.forgeops.maintenance.domain.model.WorkOrder;
import com.shubham.forgeops.maintenance.domain.model.WorkOrderStatus;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Component
public class ForgeOpsChatContextAdapter implements ForgeOpsChatContextPort
{
    private static final int MAX_WORK_ORDERS = 24;
    private static final int MAX_ASSETS = 30;

    private final MaintenanceRepositoryPort workOrders;
    private final ReferenceRepositoryPort references;
    private final Clock clock;

    public ForgeOpsChatContextAdapter(MaintenanceRepositoryPort workOrders, ReferenceRepositoryPort references, Clock clock)
    {
        this.workOrders = workOrders;
        this.references = references;
        this.clock = clock;
    }

    @Override
    public String retrieve(String question, UUID userId, ChatRole role, List<ChatTurn> history)
    {
        ChatDataIntent intent = resolveIntent(question, history);
        if (!intent.requiresData())
        {
            return "No live business records were retrieved because this is a general product or workflow question. "
                    + "Answer using FORGEOPS navigation and feature guidance only.";
        }

        String query = intent.retrievalQuery().toLowerCase(Locale.ROOT);
        boolean technician = role == ChatRole.TECHNICIAN;
        UUID technicianId = technician ? userId : null;
        Map<WorkOrderStatus, Long> statusCounts = intent.maintenanceRequested()
                ? technician ? workOrders.countsByTechnician(userId) : workOrders.countsByStatus()
                : Map.of();
        List<WorkOrder> records = intent.maintenanceRequested()
                ? selectWorkOrders(query, technicianId, role) : List.of();
        boolean fullAssetScope = intent.assetsRequested();
        List<MachineReference> machineReferences = intent.assetsRequested() || intent.maintenanceRequested()
                ? accessibleMachines(records, technician, fullAssetScope, query) : List.of();
        Map<String, Long> machineStatusCounts = fullAssetScope && !technician
                ? references.countMachineStatuses() : Map.of();

        StringBuilder context = new StringBuilder(5_000);
        context.append("Snapshot date: ").append(LocalDate.now(clock)).append(".\n");
        if (intent.maintenanceRequested())
        {
            context.append("Work-order details are read from Maintenance Service's own database.\n");
            appendMaintenanceSummary(context, statusCounts, technicianId, query);
            appendWorkOrders(context, records, role);
        }
        if (intent.assetsRequested() || !records.isEmpty())
        {
            context.append("Asset details are from Maintenance Service's local Kafka-fed machine references; ")
                    .append("they can briefly lag Asset Service. Only the fields listed here are available to this assistant.\n");
            appendMachines(context, machineReferences, technician, query, fullAssetScope, machineStatusCounts);
        }
        return context.toString();
    }

    private static ChatDataIntent resolveIntent(String question, List<ChatTurn> history)
    {
        boolean assets = asksAboutAssets(question);
        boolean maintenance = asksAboutMaintenanceRecords(question);
        if (assets || maintenance)
        {
            ChatDataIntent previous = isFollowUp(question) ? previousDataIntent(history) : null;
            if (previous != null)
            {
                return new ChatDataIntent(assets || previous.assetsRequested(),
                        maintenance || previous.maintenanceRequested(),
                        previous.retrievalQuery() + " Follow-up question: " + question);
            }
            return new ChatDataIntent(assets, maintenance, question);
        }

        if (isFollowUp(question))
        {
            ChatDataIntent previous = previousDataIntent(history);
            if (previous != null)
            {
                return new ChatDataIntent(previous.assetsRequested(), previous.maintenanceRequested(),
                        previous.retrievalQuery() + " Follow-up question: " + question);
            }
        }
        return new ChatDataIntent(false, false, question);
    }

    private static ChatDataIntent previousDataIntent(List<ChatTurn> history)
    {
        for (int index = history.size() - 1; index >= 0; index--)
        {
            String previousQuestion = history.get(index).userMessage();
            boolean previousAssets = asksAboutAssets(previousQuestion);
            boolean previousMaintenance = asksAboutMaintenanceRecords(previousQuestion);
            if (previousAssets || previousMaintenance)
            {
                return new ChatDataIntent(previousAssets, previousMaintenance, previousQuestion);
            }
        }
        return null;
    }

    private static boolean asksAboutAssets(String question)
    {
        String query = question.toLowerCase(Locale.ROOT);
        if (isWorkflowGuidance(query) && !containsSpecificDataQuestion(query))
        {
            return false;
        }
        return containsAny(query, "asset", "machine", "equipment", "manufacturer", "serial number",
                "warranty", "factory location", "asset status", "availability", "operational");
    }

    private static boolean asksAboutMaintenanceRecords(String question)
    {
        String query = question.toLowerCase(Locale.ROOT);
        if (isWorkflowGuidance(query) && !containsSpecificDataQuestion(query))
        {
            return false;
        }
        return containsAny(query, "overdue", "past due", "late maintenance", "pending", "assigned",
                "assignment", "in progress", "completed", "awaiting review", "submitted for review",
                "workload", "my work", "my tasks", "current work", "current assignment", "work order",
                "work-order", "workorder", "maintenance", "technician");
    }

    private static boolean isWorkflowGuidance(String query)
    {
        return query.startsWith("how to ") || query.startsWith("how do i ") || query.startsWith("where do i ")
                || query.startsWith("where can i ") || query.startsWith("explain how ");
    }

    private static boolean containsSpecificDataQuestion(String query)
    {
        return containsAny(query, "how many", "overdue", "past due", "pending", "assigned", "assignment",
                "show me", "list ", "status", "my work", "my tasks", "are there any", "registered");
    }

    private static boolean isFollowUp(String question)
    {
        String query = question.toLowerCase(Locale.ROOT);
        return query.matches("(?s).*\\b(it|that|those|them|this|these|there|first|second|third|previous|above|same)\\b.*")
                || containsAny(query, "which one", "the one");
    }

    private static boolean containsAny(String value, String... terms)
    {
        for (String term : terms)
        {
            if (value.contains(term))
            {
                return true;
            }
        }
        return false;
    }

    private List<WorkOrder> selectWorkOrders(String query, UUID technicianId, ChatRole role)
    {
        if (role == ChatRole.ADMIN)
        {
            return List.of();
        }
        if (query.contains("overdue") || query.contains("past due") || query.contains("late maintenance"))
        {
            return workOrders.overdueBefore(LocalDate.now(clock), technicianId, MAX_WORK_ORDERS);
        }

        List<WorkOrderStatus> statuses = requestedStatuses(query);
        if (statuses.isEmpty())
        {
            PageResult<WorkOrder> result = workOrders.search(new WorkOrderSearch(null, technicianId, null,
                    new PageSpec(0, MAX_WORK_ORDERS, "createdAt", false)));
            return result.content();
        }

        List<WorkOrder> selected = new ArrayList<>();
        for (WorkOrderStatus status : statuses)
        {
            if (selected.size() >= MAX_WORK_ORDERS)
            {
                break;
            }
            int remaining = MAX_WORK_ORDERS - selected.size();
            PageResult<WorkOrder> result = workOrders.search(new WorkOrderSearch(status, technicianId, null,
                    new PageSpec(0, remaining, "scheduledDate", true)));
            selected.addAll(result.content());
        }
        return selected;
    }

    private static List<WorkOrderStatus> requestedStatuses(String query)
    {
        if (query.contains("upcoming") || query.contains("schedule") || query.contains("scheduled maintenance"))
        {
            return List.of(WorkOrderStatus.CREATED, WorkOrderStatus.ASSIGNED);
        }
        if (query.contains("pending") || query.contains("open") || query.contains("unassigned"))
        {
            return List.of(WorkOrderStatus.CREATED, WorkOrderStatus.ASSIGNED);
        }
        if (query.contains("current work") || query.contains("current assignment") || query.contains("my workload"))
        {
            return List.of(WorkOrderStatus.CREATED, WorkOrderStatus.ASSIGNED,
                    WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.SUBMITTED_FOR_REVIEW);
        }
        if (query.contains("assigned") || query.contains("assignment"))
        {
            return List.of(WorkOrderStatus.ASSIGNED);
        }
        if (query.contains("submitted") || query.contains("awaiting review") || query.contains("review queue"))
        {
            return List.of(WorkOrderStatus.SUBMITTED_FOR_REVIEW);
        }
        if (query.contains("in progress") || query.contains("currently working"))
        {
            return List.of(WorkOrderStatus.IN_PROGRESS);
        }
        if (query.contains("completed") || query.contains("recently done") || query.contains("finished work"))
        {
            return List.of(WorkOrderStatus.COMPLETED);
        }
        return List.of();
    }

    private void appendMaintenanceSummary(StringBuilder context, Map<WorkOrderStatus, Long> statusCounts,
                                          UUID technicianId, String query)
    {
        long total = statusCounts.values().stream().mapToLong(Long::longValue).sum();
        context.append("Maintenance records visible to this role: ").append(total).append(" total.\n")
                .append("Counts by status: ");
        boolean first = true;
        for (WorkOrderStatus status : WorkOrderStatus.values())
        {
            if (!first)
            {
                context.append(", ");
            }
            context.append(status).append('=').append(statusCounts.getOrDefault(status, 0L));
            first = false;
        }
        context.append(".\n");

        if (query.contains("overdue") || query.contains("past due") || query.contains("late maintenance"))
        {
            context.append("Overdue work orders as of ").append(LocalDate.now(clock)).append(": ")
                    .append(workOrders.countOverdueBefore(LocalDate.now(clock), technicianId)).append(".\n");
        }
        if (technicianId != null)
        {
            context.append("This technician's assigned work-order total: ")
                    .append(workOrders.countForTechnician(technicianId)).append(".\n");
        }
    }

    private void appendWorkOrders(StringBuilder context, List<WorkOrder> records, ChatRole role)
    {
        if (role == ChatRole.ADMIN)
        {
            context.append("Individual work-order records are not included in the Admin context; only the totals above are available.\n");
            return;
        }
        context.append("Relevant work orders (up to ").append(MAX_WORK_ORDERS).append(" records):\n");
        if (records.isEmpty())
        {
            context.append("No matching work orders were found in the authorized scope.\n");
            return;
        }
        for (WorkOrder workOrder : records)
        {
            context.append("- ").append(workOrder.workOrderId())
                    .append(" | asset ").append(workOrder.machineId()).append(" ").append(workOrder.machineName())
                    .append(" | ").append(workOrder.type()).append(" ").append(workOrder.priority())
                    .append(" | ").append(workOrder.status())
                    .append(" | scheduled ").append(workOrder.scheduledDate())
                    .append(" | ").append(workOrder.description());
            if (role == ChatRole.MAINTENANCE_MANAGER && workOrder.technicianName() != null)
            {
                context.append(" | assigned technician ").append(workOrder.technicianName());
            }
            if (workOrder.completedAt() != null)
            {
                context.append(" | completed ").append(workOrder.completedAt());
            }
            if (workOrder.workPerformed() != null && !workOrder.workPerformed().isBlank())
            {
                context.append(" | work performed ").append(workOrder.workPerformed());
            }
            context.append("\n");
        }
    }

    private List<MachineReference> accessibleMachines(List<WorkOrder> records, boolean technician,
                                                       boolean fullAssetScope, String query)
    {
        if (!technician && fullAssetScope)
        {
            boolean attentionOnly = containsAny(query, "attention", "require attention", "unavailable");
            return references.listMachinesForAssistant(MAX_ASSETS, attentionOnly);
        }
        Map<UUID, MachineReference> assigned = new LinkedHashMap<>();
        records.stream().map(WorkOrder::assetId).distinct().forEach(id -> references.findMachine(id)
                .ifPresent(machine -> assigned.put(machine.id(), machine)));
        return List.copyOf(assigned.values());
    }

    private static void appendMachines(StringBuilder context, List<MachineReference> machines,
                                       boolean technician, String query, boolean fullAssetScope,
                                       Map<String, Long> aggregateStatusCounts)
    {
        String scope = technician ? "Machine references linked to this technician's work"
                : fullAssetScope ? "Registered machine references" : "Machine references linked to relevant work orders";
        Map<String, Long> statusCounts = aggregateStatusCounts.isEmpty()
                ? new java.util.TreeMap<>() : new LinkedHashMap<>(aggregateStatusCounts);
        if (aggregateStatusCounts.isEmpty())
        {
            machines.forEach(machine -> statusCounts.merge(machine.status(), 1L, Long::sum));
        }
        long totalVisible = aggregateStatusCounts.isEmpty()
                ? machines.size() : statusCounts.values().stream().mapToLong(Long::longValue).sum();
        long selectedTotal = totalVisible;
        context.append(scope).append(": ").append(totalVisible).append(" visible.\n");
        context.append("Asset status counts: ").append(statusCounts).append(".\n");

        List<MachineReference> selected = machines;
        if (query.contains("attention") || query.contains("require attention") || query.contains("unavailable"))
        {
            selected = machines.stream().filter(machine -> !"OPERATIONAL".equalsIgnoreCase(machine.status())).toList();
            long attentionCount = aggregateStatusCounts.isEmpty()
                    ? selected.size()
                    : aggregateStatusCounts.entrySet().stream().filter(entry -> !"OPERATIONAL".equals(entry.getKey()))
                            .mapToLong(Map.Entry::getValue).sum();
            selectedTotal = attentionCount;
            context.append("Assets requiring attention based on a non-OPERATIONAL status: ")
                    .append(attentionCount).append(".\n");
        }

        context.append("Asset fields available (up to ").append(MAX_ASSETS).append(" records):\n");
        if (selected.isEmpty())
        {
            context.append("No matching asset references were found in the authorized scope.\n");
            return;
        }
        selected.stream().limit(MAX_ASSETS).forEach(machine -> context
                .append("- ").append(machine.machineId()).append(" | ").append(machine.name())
                .append(" | department ").append(machine.department())
                .append(" | location ").append(machine.factoryLocation())
                .append(" | status ").append(machine.status()).append("\n"));
        if (selectedTotal > selected.size())
        {
            context.append("Additional matching asset records were not included in this prompt.\n");
        }
    }

    private record ChatDataIntent(boolean assetsRequested, boolean maintenanceRequested, String retrievalQuery)
    {
        private boolean requiresData()
        {
            return assetsRequested || maintenanceRequested;
        }
    }
}
