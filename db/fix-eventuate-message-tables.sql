CREATE DATABASE IF NOT EXISTS learning_orchestrator;
CREATE DATABASE IF NOT EXISTS ai_service;

CREATE TABLE IF NOT EXISTS learning_orchestrator.message (
    id VARCHAR(255) NOT NULL PRIMARY KEY,
    destination VARCHAR(255) NOT NULL,
    headers LONGTEXT NOT NULL,
    payload LONGTEXT NOT NULL,
    creation_time BIGINT,
    published TINYINT DEFAULT 0,
    message_partition INT,
    KEY message_published_idx (published),
    KEY message_destination_idx (destination)
);

ALTER TABLE learning_orchestrator.message
    ADD COLUMN IF NOT EXISTS creation_time BIGINT,
    ADD COLUMN IF NOT EXISTS message_partition INT,
    MODIFY COLUMN headers LONGTEXT NOT NULL,
    MODIFY COLUMN payload LONGTEXT NOT NULL;

CREATE TABLE IF NOT EXISTS learning_orchestrator.received_messages (
    consumer_id VARCHAR(255) NOT NULL,
    message_id VARCHAR(255) NOT NULL,
    creation_time BIGINT,
    PRIMARY KEY (consumer_id, message_id)
);

ALTER TABLE learning_orchestrator.received_messages
    ADD COLUMN IF NOT EXISTS creation_time BIGINT;

CREATE TABLE IF NOT EXISTS ai_service.message (
    id VARCHAR(255) NOT NULL PRIMARY KEY,
    destination VARCHAR(255) NOT NULL,
    headers LONGTEXT NOT NULL,
    payload LONGTEXT NOT NULL,
    creation_time BIGINT,
    published TINYINT DEFAULT 0,
    message_partition INT,
    KEY message_published_idx (published),
    KEY message_destination_idx (destination)
);

ALTER TABLE ai_service.message
    ADD COLUMN IF NOT EXISTS creation_time BIGINT,
    ADD COLUMN IF NOT EXISTS message_partition INT,
    MODIFY COLUMN headers LONGTEXT NOT NULL,
    MODIFY COLUMN payload LONGTEXT NOT NULL;

CREATE TABLE IF NOT EXISTS ai_service.received_messages (
    consumer_id VARCHAR(255) NOT NULL,
    message_id VARCHAR(255) NOT NULL,
    creation_time BIGINT,
    PRIMARY KEY (consumer_id, message_id)
);

ALTER TABLE ai_service.received_messages
    ADD COLUMN IF NOT EXISTS creation_time BIGINT;
