CREATE TABLE tasks(
    id BIGSERIAL PRIMARY KEY ,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(1000) ,
    due_date TIMESTAMP not null,
    status VARCHAR(32) not null default 'NEW' CHECK (status IN ('NEW', 'IN_PROGRESS', 'ON_HOLD','COMPLETED','CANCELLED')),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

