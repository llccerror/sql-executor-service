-- Create export tasks table
CREATE TABLE IF NOT EXISTS export_tasks (
    id BIGSERIAL PRIMARY KEY,
    task_id VARCHAR(64) UNIQUE NOT NULL,
    sql_script TEXT NOT NULL,
    status VARCHAR(20) NOT NULL,
    file_id VARCHAR(255),
    file_name VARCHAR(255),
    file_size BIGINT,
    row_count INT,
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    error_message TEXT,
    created_by VARCHAR(100) NOT NULL,
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_export_tasks_task_id ON export_tasks(task_id);
CREATE INDEX IF NOT EXISTS idx_export_tasks_created_by ON export_tasks(created_by);
CREATE INDEX IF NOT EXISTS idx_export_tasks_created_time ON export_tasks(created_time DESC);
CREATE INDEX IF NOT EXISTS idx_export_tasks_status ON export_tasks(status);
