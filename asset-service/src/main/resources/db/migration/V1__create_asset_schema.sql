create sequence machine_id_seq start with 1 increment by 1;

create table assets
(
    id uuid primary key,
    machine_id varchar(16) not null unique,
    name varchar(160) not null,
    manufacturer varchar(160),
    model_number varchar(120),
    serial_number varchar(512),
    department varchar(120) not null,
    factory_location varchar(180) not null,
    purchase_date date,
    installation_date date,
    warranty_expiry_date date,
    description varchar(4000),
    status varchar(32) not null,
    last_maintenance_date date,
    last_maintenance_event_at timestamptz,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create index idx_assets_department on assets (department);
create index idx_assets_status on assets (status);
create index idx_assets_name_lower on assets (lower(name));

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

create index idx_outbox_due on outbox_messages (next_attempt_at, created_at) where published_at is null;

create table processed_event_ids
(
    event_id uuid primary key,
    processed_at timestamptz not null
);
