-- V3 created day_of_week as SMALLINT, but the Availability entity maps it as a
-- Java int (-> INTEGER). Hibernate's schema validator rejects the mismatch on
-- startup. Widen the column to match the entity.
ALTER TABLE availabilities ALTER COLUMN day_of_week TYPE INTEGER;
