-- kitchen_db initial bootstrap migration (SRS v1.3: Kitchen & Store Ops Service)
-- Owned entities (Week 11-12 - T25/T26/T29):
-- KITCHEN_QUEUE, EMPLOYEE_PROFILES, SHIFTS, ATTENDANCES, INGREDIENTS, INVENTORY_TRANSACTIONS
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
