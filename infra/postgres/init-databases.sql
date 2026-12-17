-- ============================================================================
-- Pho Bo Duc Vong Platform - Pragmatic Database-per-Service Bootstrap
-- 1 PostgreSQL instance -> 6 logically isolated databases (no cross-DB FKs)
-- Executed automatically on first container startup via /docker-entrypoint-initdb.d
-- ============================================================================

CREATE DATABASE auth_db;
CREATE DATABASE catalog_db;
CREATE DATABASE order_db;
CREATE DATABASE payment_db;
CREATE DATABASE kitchen_db;
CREATE DATABASE analytics_db;
