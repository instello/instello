-- Run against the existing application schema before starting the updated backend.
BEGIN;

LOCK TABLE program_classes IN SHARE MODE;
LOCK TABLE student_batches IN ACCESS EXCLUSIVE MODE;

ALTER TABLE student_batches DROP CONSTRAINT IF EXISTS uk_student_batches_class_num_idx;
DROP INDEX IF EXISTS uk_student_batches_class_num_idx;
DROP INDEX IF EXISTS uk_current_student_batches_class_num_idx;

WITH current_indexes AS (
    SELECT batch.id,
           program_class.first_batch_num_idx
               + row_number() OVER (
                   PARTITION BY batch.program_class_id
                   ORDER BY batch.num_idx, batch.id
               ) - 1 AS new_num_idx
    FROM student_batches batch
    JOIN program_classes program_class ON program_class.id = batch.program_class_id
    WHERE batch.status <> 'TOMBSTONE'
)
UPDATE student_batches batch
SET num_idx = current_indexes.new_num_idx,
    updated_at = CURRENT_TIMESTAMP
FROM current_indexes
WHERE batch.id = current_indexes.id
  AND batch.num_idx <> current_indexes.new_num_idx;

CREATE UNIQUE INDEX uk_current_student_batches_class_num_idx
    ON student_batches (program_class_id, num_idx)
    WHERE status <> 'TOMBSTONE';

COMMIT;
