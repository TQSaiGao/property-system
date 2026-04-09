-- pgvector extension is created by docker/init-extensions.sql (requires superuser).
-- This migration only adds the embedding column and index (no superuser needed).

-- Add embedding column to announcements (1024-dim for Qwen text-embedding-v3)
ALTER TABLE announcements
    ADD COLUMN IF NOT EXISTS embedding vector(1024);

COMMENT ON COLUMN announcements.embedding IS 'Qwen text-embedding-v4 向量（1024维），用于语义搜索';

-- IVFFlat index for approximate nearest-neighbor search (cosine similarity)
CREATE INDEX IF NOT EXISTS idx_announcements_embedding
    ON announcements USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);

-- Embedding model config key
INSERT INTO app_config (key, value, description)
VALUES
    ('ai_embedding_model', 'text-embedding-v4', 'Qwen embedding model for semantic search')
ON CONFLICT (key) DO NOTHING;
