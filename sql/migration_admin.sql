-- =============================================================
-- 迁移脚本：管理员端核心业务（已有库增量执行）
-- 1) sys_user 新增账号状态 + 手动风险等级覆盖
-- 2) bet_contract 新增审核状态 + 下架原因
-- 3) 新建 4 张表：争议工单 / 合约审核记录 / 平台公告 / 管理员操作审计日志
-- 用法：mysql -u root -p --default-character-set=utf8mb4 bet_platform < sql/migration_admin.sql
-- =============================================================

-- 1) 用户表
ALTER TABLE sys_user
  ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '账号状态：NORMAL/BANNED' AFTER role,
  ADD COLUMN manual_risk_level VARCHAR(20) NULL COMMENT '手动风险等级覆盖：LOW/MEDIUM/HIGH' AFTER status;

-- 2) 合约表
ALTER TABLE bet_contract
  ADD COLUMN audit_status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '审核状态：NORMAL/TAKEN_DOWN' AFTER is_deleted,
  ADD COLUMN audit_reason VARCHAR(255) NULL COMMENT '下架原因摘要' AFTER audit_status;

-- 历史数据兜底
UPDATE sys_user SET status = 'NORMAL' WHERE status IS NULL;
UPDATE bet_contract SET audit_status = 'NORMAL' WHERE audit_status IS NULL;

-- 3) 争议仲裁工单表
CREATE TABLE IF NOT EXISTS sys_dispute_ticket (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  contract_id  BIGINT UNSIGNED NOT NULL COMMENT '争议目标合约',
  applicant_id BIGINT UNSIGNED NULL COMMENT '发起人 user_id，NULL=管理员发起',
  title        VARCHAR(100) NOT NULL COMMENT '争议事由摘要',
  description  VARCHAR(500) NULL COMMENT '争议详情',
  status       VARCHAR(20) NOT NULL DEFAULT 'OPEN' COMMENT '工单状态：OPEN/PROCESSING/RESOLVED/CLOSED',
  result       VARCHAR(20) NULL COMMENT '裁定结果：SUCCESS/FAIL（可空=未裁定）',
  result_note  VARCHAR(500) NULL COMMENT '裁定说明',
  handled_by   BIGINT UNSIGNED NULL COMMENT '处理管理员 user_id',
  handled_at   DATETIME NULL,
  created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_contract (contract_id),
  KEY idx_status (status),
  KEY idx_applicant (applicant_id)
) ENGINE=InnoDB COMMENT='争议仲裁工单表';

-- 4) 合约审核记录表（内容审核 + 虚假履约核查，只增不改）
CREATE TABLE IF NOT EXISTS sys_contract_audit (
  id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  contract_id    BIGINT UNSIGNED NOT NULL COMMENT '被审核合约',
  audit_type     VARCHAR(30) NOT NULL COMMENT '审核类型：CONTENT/FAKE_PROOF',
  violation_type VARCHAR(30) NULL COMMENT '违规类型，PASS 时为 NULL',
  reason         VARCHAR(500) NULL COMMENT '违规描述/核查结论',
  action         VARCHAR(20) NOT NULL COMMENT '处置动作：PASS/FLAG/TAKEDOWN',
  auditor_id     BIGINT UNSIGNED NOT NULL COMMENT '审核管理员 user_id',
  audited_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_contract (contract_id),
  KEY idx_audit_type (audit_type),
  KEY idx_auditor (auditor_id)
) ENGINE=InnoDB COMMENT='合约审核记录表（内容审核 + 虚假履约核查）';

-- 5) 平台公告表
CREATE TABLE IF NOT EXISTS sys_announcement (
  id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  title        VARCHAR(100) NOT NULL COMMENT '公告标题',
  content      TEXT NOT NULL COMMENT '公告正文',
  status       VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT/PUBLISHED/OFFLINE',
  publisher_id BIGINT UNSIGNED NULL COMMENT '发布管理员 user_id',
  published_at DATETIME NULL,
  offline_at   DATETIME NULL,
  is_deleted   TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_status_published (status, published_at)
) ENGINE=InnoDB COMMENT='平台公告表';

-- 6) 管理员操作审计日志表（只增不改）
CREATE TABLE IF NOT EXISTS sys_admin_audit_log (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  admin_id    BIGINT UNSIGNED NOT NULL COMMENT '操作管理员 user_id',
  action      VARCHAR(50) NOT NULL COMMENT '操作类型',
  target_type VARCHAR(30) NOT NULL COMMENT '目标类型：USER/CONTRACT/ANNOUNCEMENT/TICKET',
  target_id   BIGINT UNSIGNED NULL COMMENT '目标 ID',
  detail      VARCHAR(500) NULL COMMENT '操作详情摘要',
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_admin_time (admin_id, created_at),
  KEY idx_target (target_type, target_id)
) ENGINE=InnoDB COMMENT='管理员操作审计日志表';
