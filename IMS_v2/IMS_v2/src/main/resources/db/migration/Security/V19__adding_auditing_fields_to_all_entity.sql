/*
drop table if exists session_mst;
drop index if exists idx_session_mst_refresh_token;
*/
-- V20__adding_auditing_fields_to_all_entities.sql
ALTER TABLE patient_mst_sb
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;

ALTER TABLE patient_insurance_sb
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE case_mst
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;

ALTER TABLE office_mst_sb
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE doctor_mst_sb
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE icd_mst
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE visit_type
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;

ALTER TABLE visit_note
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE careplan_mst
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE vn_careplan_mst
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE vn_careplan_icd_map
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;

ALTER TABLE diagnosis_mst
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE diagnosis_icd_mapping
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;

ALTER TABLE lab_order_hdr
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE vn_lab_order
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;
ALTER TABLE vn_lab_order_icd_map
    ADD COLUMN  IF NOT EXISTS created_by BIGINT DEFAULT -1,
    ADD COLUMN  IF NOT EXISTS updated_by BIGINT;

