-- H2(PostgreSQL 모드)와 PostgreSQL에서 모두 동작하는 SQL만 쓴다.
-- 모든 테이블은 BaseEntity 컬럼(id, 감사 컬럼 6개)을 가진다.
create table greeting (
    id         uuid                     primary key, -- UUIDv7, 애플리케이션에서 생성
    name       varchar(50)              not null,
    message    varchar(100)             not null,
    created_by varchar(100)             not null,
    created_at timestamp with time zone not null,
    updated_by varchar(100)             not null,
    updated_at timestamp with time zone not null,
    deleted_by varchar(100),
    deleted_at timestamp with time zone
);

create index idx_greeting_name on greeting (name);
