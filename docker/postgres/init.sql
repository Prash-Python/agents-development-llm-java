-- Bootstrap script run by the official pgvector image on first launch.
-- Application schema is then managed by Flyway migrations inside vector-store.
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
