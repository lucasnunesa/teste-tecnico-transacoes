-- Schema for Transacao table. This will be executed by Spring Boot on startup
CREATE TABLE IF NOT EXISTS transacao (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  valor DECIMAL(19,2) NOT NULL,
  data_hora TIMESTAMP WITH TIME ZONE NOT NULL
);

