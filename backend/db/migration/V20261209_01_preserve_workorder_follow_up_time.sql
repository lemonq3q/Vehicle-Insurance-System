-- 修复维护写入覆盖工单最后跟进时间。执行前停止工单写入及维护任务。
-- 已执行 V20261130_01 的库执行本文件即可；尚未执行的库先执行本文件，
-- 使后续 V20261130_01 的统计初始化也能保留原时间。
-- 本文件沿用连接当前选择的库。执行前确认 SELECT DATABASE() 返回目标库。
-- 如下查询应只看到项目已知的 UPDATE 触发器；如有其他触发器，请先审阅其定义。
SELECT TRIGGER_NAME, ACTION_STATEMENT
FROM information_schema.TRIGGERS
WHERE TRIGGER_SCHEMA = DATABASE() AND EVENT_OBJECT_TABLE = 'biz_workorder'
  AND EVENT_MANIPULATION = 'UPDATE';

-- 普通业务更新仍自动刷新时间，显式 SET updated_at=updated_at 的维护操作保留旧值。
-- 此改动只影响后续写入，历史时间须依据备份或 binlog 单独恢复。
ALTER TABLE biz_workorder
    MODIFY COLUMN updated_at DATETIME NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间';

DROP TRIGGER IF EXISTS trg_m261107_workorder_bu;
DROP TRIGGER IF EXISTS trg_biz_workorder_bu;
