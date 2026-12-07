# Institution uniqueness upgrade

Institution slugs identify institutions across organizations. Slugs are stored
in lowercase, and codes retain their existing global uniqueness.

For an existing PostgreSQL database, check for duplicates first. Resolve any
rows these queries report before applying the migration.

```sql
SELECT lower(slug), count(*) FROM institutions
GROUP BY lower(slug) HAVING count(*) > 1;

SELECT code, count(*) FROM institutions
GROUP BY code HAVING count(*) > 1;
```

Apply this once, before deploying the application that translates named
constraint violations. It is intended for databases that have yet to add the
new named constraints. Fresh installations receive them from the entity mapping.

```sql
BEGIN;
LOCK TABLE institutions IN ACCESS EXCLUSIVE MODE;

UPDATE institutions SET slug = lower(slug) WHERE slug <> lower(slug);

ALTER TABLE institutions
  ADD CONSTRAINT uk_institution_slug UNIQUE (slug),
  ADD CONSTRAINT uk_institution_code UNIQUE (code),
  ADD CONSTRAINT ck_institution_slug_lowercase CHECK (slug = lower(slug));

DO $$
DECLARE
  legacy_constraint text;
BEGIN
  FOR legacy_constraint IN
    SELECT conname
    FROM pg_constraint
    WHERE conrelid = 'institutions'::regclass
      AND contype = 'u'
      AND conname NOT IN ('uk_institution_slug', 'uk_institution_code')
      AND pg_get_constraintdef(oid) IN ('UNIQUE (slug)', 'UNIQUE (code)', 'UNIQUE (slug, code)')
  LOOP
    EXECUTE format('ALTER TABLE institutions DROP CONSTRAINT %I', legacy_constraint);
  END LOOP;
END $$;

COMMIT;
```
