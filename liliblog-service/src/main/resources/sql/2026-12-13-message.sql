-- 已有数据库升级脚本：新增留言表（关于页留言板）
-- 全新安装直接使用 init.sql，无需执行本文件。

CREATE TABLE IF NOT EXISTS `message` (
  `id`             bigint       NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  `scene`          varchar(32)  NOT NULL COMMENT '留言场景，如 about',
  `content`        varchar(500) NOT NULL COMMENT '留言内容',
  `parent_id`      bigint       NOT NULL DEFAULT 0 COMMENT '父留言ID，0-一级留言',
  `root_id`        bigint       NULL DEFAULT NULL COMMENT '根留言ID，一级留言为自身ID',
  `status`         tinyint      NOT NULL DEFAULT 0 COMMENT '状态，0-审核中，1-已发布',
  `user_id`        bigint       NULL DEFAULT NULL COMMENT '登录用户ID，游客为空',
  `guest_nickname` varchar(32)  NULL DEFAULT NULL COMMENT '游客昵称',
  `guest_email`    varchar(128) NULL DEFAULT NULL COMMENT '游客邮箱，仅管理端可见',
  `guest_avatar`   varchar(32)  NULL DEFAULT NULL COMMENT '游客头像标识，preset:0 ~ preset:35',
  `ip_address`     varchar(64)  NULL DEFAULT NULL COMMENT '留言者IP',
  `user_agent`     varchar(512) NULL DEFAULT NULL COMMENT '用户代理',
  `create_time`    datetime     NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `create_by`      bigint       NULL DEFAULT NULL COMMENT '创建者，游客为空',
  `deleted`        tinyint(1)   NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_message_scene` (`scene` ASC, `status` ASC, `parent_id` ASC, `create_time` ASC) USING BTREE,
  INDEX `idx_message_root` (`root_id` ASC, `deleted` ASC, `id` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '留言表'
  ROW_FORMAT = DYNAMIC;
