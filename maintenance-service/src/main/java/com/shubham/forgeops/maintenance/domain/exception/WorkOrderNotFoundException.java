package com.shubham.forgeops.maintenance.domain.exception;

public class WorkOrderNotFoundException extends RuntimeException
{
    public WorkOrderNotFoundException()
    {
        super("Work order was not found.");
    }
}
