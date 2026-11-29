-- 已有数据库升级脚本：新增游戏最高分排行表
-- 全新安装直接使用 init.sql，无需执行本文件。

CREATE TABLE IF NOT EXISTS `game_score` (
  `id`          bigint      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `game_code`   varchar(32) NOT NULL DEFAULT 'snake' COMMENT '游戏标识',
  `user_id`     bigint      NOT NULL COMMENT '用户ID',
  `best_score`  int         NOT NULL DEFAULT 0 COMMENT '历史最高分',
  `achieved_at` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '最高分达成时间',
  `create_time` datetime    NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime    NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by`   bigint      NULL DEFAULT NULL COMMENT '创建者',
  `update_by`   bigint      NULL DEFAULT NULL COMMENT '更新者',
  `deleted`     tinyint(1)  NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_game_user` (`game_code`, `user_id`) USING BTREE,
  INDEX `idx_rank` (`game_code`, `best_score` DESC, `achieved_at` ASC) USING BTREE
) ENGINE = InnoDB
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '游戏最高分排行表'
  ROW_FORMAT = DYNAMIC;
