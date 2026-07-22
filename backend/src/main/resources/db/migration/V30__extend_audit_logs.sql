ALTER TABLE audit_logs
ADD COLUMN browser VARCHAR(255),
ADD COLUMN operating_system VARCHAR(255),
ADD COLUMN device_name VARCHAR(255),
ADD COLUMN request_id VARCHAR(255),
ADD COLUMN endpoint VARCHAR(255),
ADD COLUMN http_method VARCHAR(10),
ADD COLUMN execution_time_ms BIGINT,
ADD COLUMN execution_category VARCHAR(10),
ADD COLUMN entity_type VARCHAR(100),
ADD COLUMN entity_id VARCHAR(255),
ADD COLUMN old_value TEXT,
ADD COLUMN new_value TEXT,
ADD COLUMN status VARCHAR(20),
ADD COLUMN failure_reason TEXT,
ADD COLUMN http_status INT,
ADD COLUMN module VARCHAR(100);

CREATE INDEX idx_audit_logs_request_id ON audit_logs(request_id);
CREATE INDEX idx_audit_logs_status ON audit_logs(status);
CREATE INDEX idx_audit_logs_module ON audit_logs(module);
