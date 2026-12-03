create sequence work_order_id_seq start with 1 increment by 1;

create table machine_references
(
    id uuid primary key,
    machine_id varchar(16) not null,
    name varchar(160) not null,
    department varchar(120) not null,
    factory_location varchar(180) not null,
    status varchar(32) not null,
    updated_at timestamptz not null
);
create unique index uq_machine_reference_code on machine_references(machine_id);

create table technician_references
(
    id uuid primary key,
    email varchar(512) not null,
    display_name varchar(180) not null,
    role varchar(40) not null,
    active boolean not null,
    updated_at timestamptz not null
);
create index idx_technician_reference_assignable on technician_references(role, active, display_name);

create table maintenance_work_orders
(
    id uuid primary key,
    work_order_number varchar(20) not null unique,
    asset_id uuid not null,
    machine_id varchar(16) not null,
    machine_name varchar(160) not null,
    type varchar(24) not null,
    description varchar(3000) not null,
    priority varchar(24) not null,
    technician_id uuid,
    technician_name varchar(180),
    scheduled_date date,
    started_at timestamptz,
    completed_at timestamptz,
    work_performed text,
    spare_parts_used text,
    labour_hours numeric(9, 2),
    maintenance_cost numeric(14, 2),
    technician_notes text,
    manager_review_notes text,
    status varchar(32) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);
create index idx_work_orders_status on maintenance_work_orders(status);
create index idx_work_orders_technician on maintenance_work_orders(technician_id, status);
create index idx_work_orders_asset on maintenance_work_orders(asset_id, completed_at);

create table work_order_history
(
    id uuid primary key,
    work_order_id uuid not null references maintenance_work_orders(id),
    actor_id uuid not null,
    actor_name varchar(180) not null,
    action varchar(40) not null,
    note text,
    occurred_at timestamptz not null
);
create index idx_work_order_history_order on work_order_history(work_order_id, occurred_at);

create table outbox_messages
(
    event_id uuid primary key,
    topic varchar(200) not null,
    event_type varchar(100) not null,
    version integer not null,
    aggregate_id uuid not null,
    correlation_id varchar(120),
    payload text not null,
    created_at timestamptz not null,
    next_attempt_at timestamptz not null,
    attempts integer not null default 0,
    published_at timestamptz,
    last_error varchar(500)
);
create index idx_outbox_due on outbox_messages(next_attempt_at, created_at) where published_at is null;

create table processed_event_ids
(
    event_id uuid primary key,
    processed_at timestamptz not null
);
