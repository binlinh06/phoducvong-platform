-- auth_db initial bootstrap migration (SRS v1.3: Auth & User Service)
-- Owned entities (Week 2 - T04/T06/T21): STORES, USERS, ROLES, USER_ROLES, CUSTOMER_PROFILES, ADDRESS_BOOK, AUDIT_LOGS
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
