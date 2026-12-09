package com.example.insurancesystem.statistics;

import com.example.insurancesystem.domain.workorder.Workorder;
import java.math.BigDecimal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 计算单张工单对企业日统计的贡献，并在承保事务中原子调整计数及金额。
 * 调用方先锁工单，再读取金额和更新统计行，与日维护使用相同的写入顺序。
 */
@Component
public class WorkorderStatisticsContribution {
    static final String UPSTREAM = "COALESCE(upstream_commercial_amount,0)+COALESCE(upstream_compulsory_amount,0)"
            + "+COALESCE(upstream_vehicle_and_vessel_tax_amount,0)+COALESCE(upstream_non_motor_amount,0)";
    static final String DOWNSTREAM = "COALESCE(downstream_commercial_amount,0)+COALESCE(downstream_compulsory_amount,0)"
            + "+COALESCE(downstream_vehicle_and_vessel_tax_amount,0)+COALESCE(downstream_non_motor_amount,0)";
    private final JdbcTemplate jdbc;

    /**
     * 使用与工单和日维护相同的数据源，以便 JDBC 更新加入当前事务。
     */
    public WorkorderStatisticsContribution(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * 读取已锁定工单的有效金额行。缺少金额行时显示零贡献，仍可贡献一张完成工单。
     */
    public Amounts read(Workorder order) {
        return jdbc.queryForObject("SELECT COALESCE(SUM(" + UPSTREAM + "),0),COALESCE(SUM(" + DOWNSTREAM
                        + "),0) FROM biz_workorder_quote WHERE enterprise_id=? AND workorder_id=? AND deleted=0",
                (row, index) -> new Amounts(row.getBigDecimal(1), row.getBigDecimal(2)),
                order.getEnterpriseId(), order.getId());
    }

    /**
     * 按原完成日调整已有统计行。普通承保资料编辑的数量差额为零，无金额变化时跳过写入；
     * 已计入却找不到统计行时抛出异常，由调用事务回滚承保资料与状态变更。
     */
    public void adjust(Workorder order, int count, Amounts delta) {
        if (count == 0 && delta.income.signum() == 0 && delta.cost.signum() == 0) return;
        int updated = jdbc.update("UPDATE monitor_enterprise_daily_usage "
                        + "SET processed_workorder_count=CAST(processed_workorder_count AS SIGNED)+?,"
                        + "upstream_income=upstream_income+?,downstream_cost=downstream_cost+?,"
                        + "profit_amount=profit_amount+?,calculated_at=NOW() "
                        + "WHERE enterprise_id=? AND stat_date=DATE(FROM_UNIXTIME(?))",
                count, delta.income, delta.cost, delta.income.subtract(delta.cost),
                order.getEnterpriseId(), order.getFinishTime());
        if (updated != 1) throw new IllegalStateException("已计入统计的工单缺少对应日统计记录");
    }

    /**
     * 表示同一工单的收入、成本或二者的变化量。利润由收入减成本派生。
     */
    public record Amounts(BigDecimal income, BigDecimal cost) {
        /**
         * 计算保存前后金额差额，用于同一完成日的承保资料编辑。
         */
        public Amounts minus(Amounts before) {
            return new Amounts(income.subtract(before.income), cost.subtract(before.cost));
        }

        /**
         * 将原贡献转换为撤销时的负向差额。
         */
        public Amounts negate() {
            return new Amounts(income.negate(), cost.negate());
        }
    }
}
