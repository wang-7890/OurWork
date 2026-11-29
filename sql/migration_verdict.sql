-- =============================================================
-- 迁移脚本：问题1/2/3 的数据库字段变更（已有库增量执行）
-- 1) sys_user 增加 role 列（角色：USER/ADMIN）
-- 2) bet_contract 增加 verdict_source / verdict_by 列
-- 3) settle_result 语义统一为 Verdict 取值 SUCCESS/FAIL（历史数据为 FAILED 的迁移为 FAIL）
-- 用法：mysql -u root -p --default-character-set=utf8mb4 bet_platform < sql/migration_verdict.sql
-- =============================================================
ALTER TABLE sys_user
    ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：USER/AD
MIN' AFTER avatar;

ALTER TABLE bet_contract
  ADD COLUMN verdict_source VARCHAR(20) NULL COMMENT '裁决来源：WITNESS/ADMIN' AFTER settle_result,
  ADD COLUMN verdict_by BIGINT UNSIGNED NULL COMMENT '裁决人ID（管理员兜底时记录管理员ID，见证人集体裁决为NULL）' AFTER verdict_source;

-- 历史已结算合约的 settle_result 统一为 SUCCESS/FAIL；已经结算的默认视为见证人裁决
UPDATE bet_contract
   SET settle_result = 'FAIL'
 WHERE settle_result = 'FAILED';

UPDATE bet_contract
   SET verdict_source = 'WITNESS'
 WHERE status IN ('SUCCESS','FAILED') AND verdict_source IS NULL;
