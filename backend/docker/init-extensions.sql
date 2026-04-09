-- This script runs as the postgres superuser when the container first starts.
-- It creates the pgvector extension so that Flyway migrations (running as 'tq' user)
-- can use the vector type without needing superuser privileges.

CREATE EXTENSION IF NOT EXISTS vector;
