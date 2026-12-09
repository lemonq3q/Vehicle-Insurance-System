-- 承保日统计标记：默认 0，业务统计写入与置 1 由维护程序在同一事务完成。
-- 部署前审阅历史汇总及其明细保留范围；应用上线后，维护任务会分批重算有待计入工单的历史企业日。
-- 请在停止旧版承保写入和日维护后执行。MySQL ALTER TABLE 会隐式提交。
-- 首次安装请先执行 V20261209_01_preserve_workorder_follow_up_time.sql，避免历史初始化刷新原跟进时间。
ALTER TABLE biz_workorder
    ADD COLUMN statistics_included TINYINT NOT NULL DEFAULT 0 COMMENT '当前承保贡献是否已计入日统计',
    ADD INDEX idx_workorder_stats_pending (status, deleted, statistics_included, finish_time, enterprise_id),
    ADD INDEX idx_workorder_stats_day (status, deleted, finish_time, enterprise_id);

-- 归档任务按源表列复制，需要保持归档表列兼容。
ALTER TABLE biz_workorder_archive
    ADD COLUMN statistics_included TINYINT NOT NULL DEFAULT 0 COMMENT '归档时当前承保贡献的统计标记';

-- 初始化已有终算日，防止切换后首次维护前的承保撤回遗漏扣减。
-- 只校正存在有效在线工单完成记录的企业日；历史无在线明细的汇总保留。
-- 若业务保留期已使某日明细部分缺失，执行前须审阅该日汇总是否应按当前在线工单口径覆盖。
START TRANSACTION;

UPDATE biz_workorder w
JOIN monitor_enterprise_daily_usage d
  ON d.enterprise_id=w.enterprise_id AND d.stat_date=DATE(w.finish_time)
SET w.statistics_included=1, w.updated_at=w.updated_at
WHERE w.deleted=0 AND w.status=10 AND d.is_finalized=1 AND d.stat_date<CURRENT_DATE();

UPDATE monitor_enterprise_daily_usage d
JOIN (
    SELECT w.enterprise_id, DATE(w.finish_time) AS stat_date,
           SUM(w.statistics_included=1) AS completed,
           SUM(IF(w.statistics_included=1, COALESCE(q.income,0), 0)) AS income,
           SUM(IF(w.statistics_included=1, COALESCE(q.cost,0), 0)) AS cost
    FROM biz_workorder w
    LEFT JOIN (
        SELECT enterprise_id, workorder_id,
               SUM(COALESCE(upstream_commercial_amount,0)+COALESCE(upstream_compulsory_amount,0)
                   +COALESCE(upstream_vehicle_and_vessel_tax_amount,0)+COALESCE(upstream_non_motor_amount,0)) AS income,
               SUM(COALESCE(downstream_commercial_amount,0)+COALESCE(downstream_compulsory_amount,0)
                   +COALESCE(downstream_vehicle_and_vessel_tax_amount,0)+COALESCE(downstream_non_motor_amount,0)) AS cost
        FROM biz_workorder_quote WHERE deleted=0
        GROUP BY enterprise_id, workorder_id
    ) q ON q.enterprise_id=w.enterprise_id AND q.workorder_id=w.id
    WHERE w.deleted=0 AND w.finish_time<CURRENT_DATE()
    GROUP BY w.enterprise_id, DATE(w.finish_time)
) totals ON totals.enterprise_id=d.enterprise_id AND totals.stat_date=d.stat_date
SET d.processed_workorder_count=totals.completed, d.upstream_income=totals.income,
    d.downstream_cost=totals.cost, d.profit_amount=totals.income-totals.cost, d.calculated_at=NOW()
WHERE d.is_finalized=1;

COMMIT;
