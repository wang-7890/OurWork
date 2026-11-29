-- =============================================================
-- 微承诺对赌平台 · 数据库初始化脚本（MySQL 8.0）
-- 与《doc/微承诺对赌平台-数据库设计文档.md》第 3 章一一对应
-- 用法：mysql -u root -p --default-character-set=utf8mb4 < sql/schema.sql
-- 注意：必须加 --default-character-set=utf8mb4（中文 Windows 下不加会导致注释乱码）
-- =============================================================

CREATE DATABASE IF NOT EXISTS bet_platform
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bet_platform;

CREATE TABLE sys_user (
  id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username   VARCHAR(20)  NOT NULL,
  password   VARCHAR(100) NOT NULL,
  nickname   VARCHAR(30)  NOT NULL,
  avatar     VARCHAR(255) NULL,
  role       VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色：USER/ADMIN',
  status     VARCHAR(20)  NOT NULL DEFAULT 'NORMAL' COMMENT '账号状态：NORMAL/BANNED',
  manual_risk_level VARCHAR(20) NULL COMMENT '手动风险等级覆盖：LOW/MEDIUM/HIGH',
  balance    INT NOT NULL DEFAULT 1000 COMMENT '可用余额',
  frozen     INT NOT NULL DEFAULT 0    COMMENT '冻结金额',
  is_deleted TINYINT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='用户表';

CREATE TABLE bet_contract (
  id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id            BIGINT UNSIGNED NOT NULL,
  title              VARCHAR(50)  NOT NULL,
  description        VARCHAR(500) NULL,
  category           VARCHAR(20)  NOT NULL DEFAULT 'OTHER',
  deposit            INT NOT NULL COMMENT '押金',
  status             VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE'
                     COMMENT 'ACTIVE/VOTING/SUCCESS/FAILED',
  deadline           DATETIME NOT NULL,
  settled_at         DATETIME NULL,
  settle_result      VARCHAR(20) NULL COMMENT '裁决结果：SUCCESS/FAIL（与 Verdict 枚举一致）',
  verdict_source     VARCHAR(20) NULL COMMENT '裁决来源：WITNESS/ADMIN',
  verdict_by         BIGINT UNSIGNED NULL COMMENT '裁决人ID（管理员兜底时记录管理员ID，见证人集体裁决为NULL）',
  proof_content      VARCHAR(500) NULL,
  proof_images       JSON NULL,
  proof_submitted_at DATETIME NULL,
  view_count         INT NOT NULL DEFAULT 0,
  is_deleted         TINYINT NOT NULL DEFAULT 0,
  audit_status       VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '审核状态：NORMAL/TAKEN_DOWN',
  audit_reason       VARCHAR(255) NULL COMMENT '下架原因摘要',
  created_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user (user_id),
  KEY idx_status_deadline (status, deadline),
  KEY idx_created (created_at)
) ENGINE=InnoDB COMMENT='对赌合约表';

CREATE TABLE bet_contract_witness (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  contract_id BIGINT UNSIGNED NOT NULL,
  user_id     BIGINT UNSIGNED NOT NULL,
  accepted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_contract_user (contract_id, user_id),
  KEY idx_user (user_id)
) ENGINE=InnoDB COMMENT='合约见证人表';

CREATE TABLE bet_vote (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  contract_id BIGINT UNSIGNED NOT NULL,
  user_id     BIGINT UNSIGNED NOT NULL,
  verdict     VARCHAR(10) NOT NULL COMMENT 'SUCCESS/FAIL',
  comment     VARCHAR(200) NULL,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_contract_user (contract_id, user_id),
  KEY idx_contract (contract_id)
) ENGINE=InnoDB COMMENT='见证人投票表';

CREATE TABLE acc_transaction (
  id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id       BIGINT UNSIGNED NOT NULL,
  contract_id   BIGINT UNSIGNED NULL,
  type          VARCHAR(20) NOT NULL COMMENT 'GIFT/FREEZE/UNFREEZE/DEDUCT',
  amount        INT NOT NULL COMMENT '变动金额，正数，方向由type决定',
  balance_after INT NOT NULL COMMENT '变动后可用余额',
  frozen_after  INT NOT NULL COMMENT '变动后冻结金额',
  remark        VARCHAR(100) NULL,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_time (user_id, created_at),
  KEY idx_contract (contract_id)
) ENGINE=InnoDB COMMENT='资金流水表（只增不改）';

CREATE TABLE sys_notification (
  id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  user_id     BIGINT UNSIGNED NOT NULL,
  type        VARCHAR(30)  NOT NULL,
  title       VARCHAR(100) NOT NULL,
  contract_id BIGINT UNSIGNED NULL,
  is_read     TINYINT NOT NULL DEFAULT 0,
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_user_read (user_id, is_read)
) ENGINE=InnoDB COMMENT='站内通知表';

CREATE TABLE sys_dispute_ticket (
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

CREATE TABLE sys_contract_audit (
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

CREATE TABLE sys_announcement (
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

CREATE TABLE sys_admin_audit_log (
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
