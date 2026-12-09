package com.example.insurancesystem.domain.workorder;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Data
@TableName(value = "biz_workorder")
@AllArgsConstructor
@NoArgsConstructor
/**
 * 车险工单主实体，承载投保流程状态、客户车辆、上下游机构、创建时间及超额配额最近扣费日等核心字段。
 */
public class Workorder {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long enterpriseId;

    private String submitterName;

    private String code;

    private Integer type;

    private Integer ownerType;

    private String organizationName;

    private String socialCreditCode;

    private Long createMerchantId;

    private Long handleMerchantId;

    private String areaCode;

    private Long commercialInsuranceStartTime;

    private Long compulsoryInsuranceStartTime;

    /**
     * 三类保单真实资料。起终期统一使用 Unix 秒，历史未识别字段保持空值；
     * 起期均在主表，金额通过 quote 保存，人工确认后可接入 OCR 识别结果。
     */
    private Long nonMotorInsuranceStartTime;

    private String commercialInsurerName;

    private String compulsoryInsurerName;

    private String nonMotorInsurerName;

    private String nonMotorPolicyNo;

    private Long commercialInsuranceEndTime;

    private Long compulsoryInsuranceEndTime;

    private Long nonMotorInsuranceEndTime;


    private Long insuranceMerchantId;

    private String remark;

    private String ownerPhone;

    private String ownerIdNum;

    private String ownerName;

    @TableField(exist = false)
    private String quotationNo;

    @TableField(exist = false)
    private BigDecimal commercialAmount;

    @TableField(exist = false)
    private BigDecimal compulsoryAmount;

    @TableField(exist = false)
    private BigDecimal vehicleAndTaxAmount;

    @TableField(exist = false)
    private BigDecimal nonMotorAmount;

    @TableField(exist = false)
    private String nonMotorInsuranceName;

    @TableField(exist = false)
    private BigDecimal nonMotorCoverageAmount;

    @TableField(exist = false)
    private Integer upstreamComputeType;

    @TableField(exist = false)
    private BigDecimal upstreamCommercialPercentage;

    @TableField(exist = false)
    private BigDecimal upstreamCompulsoryPercentage;

    @TableField(exist = false)
    private BigDecimal upstreamVehicleAndVesselTaxPercentage;

    @TableField(exist = false)
    private BigDecimal upstreamNonMotorPercentage;

    @TableField(exist = false)
    private BigDecimal upstreamCommercialAmount;

    @TableField(exist = false)
    private BigDecimal upstreamCompulsoryAmount;

    @TableField(exist = false)
    private BigDecimal upstreamVehicleAndVesselTaxAmount;

    @TableField(exist = false)
    private BigDecimal upstreamNonMotorAmount;

    @TableField(exist = false)
    private Integer downstreamComputeType;

    @TableField(exist = false)
    private BigDecimal downstreamCommercialPercentage;

    @TableField(exist = false)
    private BigDecimal downstreamCompulsoryPercentage;

    @TableField(exist = false)
    private BigDecimal downstreamVehicleAndVesselTaxPercentage;

    @TableField(exist = false)
    private BigDecimal downstreamNonMotorPercentage;

    @TableField(exist = false)
    private BigDecimal downstreamCommercialAmount;

    @TableField(exist = false)
    private BigDecimal downstreamCompulsoryAmount;

    @TableField(exist = false)
    private BigDecimal downstreamVehicleAndVesselTaxAmount;

    @TableField(exist = false)
    private BigDecimal downstreamNonMotorAmount;

    @TableField(exist = false)
    private String quotationRemark;

    @TableField(exist = false)
    private String quotationFailedRemark;

    @TableField(exist = false)
    private BigDecimal requiredPayAmount;

    @TableField(exist = false)
    private String payName;

    @TableField(exist = false)
    private String payIdNum;

    @TableField(exist = false)
    private String payBank;

    @TableField(exist = false)
    private String payBankCardNum;

    @TableField(exist = false)
    private String payRemark;

    @TableField(exist = false)
    private String payFailedRemark;

    @TableField(exist = false)
    private String underwritingRemark;

    @TableField(exist = false)
    private String underwritingFailedRemark;

    @TableField(exist = false)
    private String commercialPolicyNo;

    @TableField(exist = false)
    private String compulsoryPolicyNo;

    @TableField(exist = false)
    private String trackingNum;

    @TableField(exist = false)
    private String logisticsCompany;

    @TableField(exist = false)
    private String acceptInsuranceRemark;

    @TableField(exist = false)
    private String acceptInsuranceFailedRemark;

    @TableField(exist = false)
    private Long createTime;

    @TableField(exist = false)
    private Long updateTime;

    @TableField(exist = false)
    private Long quotationTime;

    @TableField(exist = false)
    private Long underwritingTime;

    @TableField(exist = false)
    private Long finishTime;

    @TableField("created_by")
    private Long createBy;

    @TableField("updated_by")
    private Long updateBy;

    @TableField("handle_by")
    private Long handleBy;

    private Integer status;
    /** 当前承保贡献是否已计入企业日统计，由承保事务与日维护管理。 */
    private Integer statisticsIncluded;

    private Integer commercialRenewalStatus;
    private Integer commercialRenewalCycle;
    private Integer compulsoryRenewalStatus;
    private Integer compulsoryRenewalCycle;

    private Integer remindStatus;

    private Integer renewalStatusCycle;

    private Integer renewalReminderDisabled;

    private String followUpRes;

    @TableField("deleted")
    private Integer isDelete;

    /**
     * 从聚合详情 DTO 复制工单主表字段，供保存编辑结果时剥离证件、文件和保险等关联对象。
     * 构造过程只做字段映射，不执行金额重算，调用方可在需要时显式调用 computeAmount。
     */
    public Workorder(WorkorderDTO workorderDTO){
        this.id = workorderDTO.getId();
        this.code = workorderDTO.getCode();
        this.type = workorderDTO.getType();
        this.ownerType = workorderDTO.getOwnerType();
        this.organizationName = workorderDTO.getOrganizationName();
        this.socialCreditCode = workorderDTO.getSocialCreditCode();
        this.createMerchantId = workorderDTO.getCreateMerchantId();
        this.submitterName = workorderDTO.getSubmitterName();
        this.handleMerchantId = workorderDTO.getHandleMerchantId();
        this.areaCode = workorderDTO.getAreaCode();
        this.commercialInsuranceStartTime = workorderDTO.getCommercialInsuranceStartTime();
        this.compulsoryInsuranceStartTime = workorderDTO.getCompulsoryInsuranceStartTime();
        this.nonMotorInsuranceStartTime = workorderDTO.getNonMotorInsuranceStartTime();
        this.commercialInsurerName = workorderDTO.getCommercialInsurerName();
        this.compulsoryInsurerName = workorderDTO.getCompulsoryInsurerName();
        this.nonMotorInsurerName = workorderDTO.getNonMotorInsurerName();
        this.nonMotorPolicyNo = workorderDTO.getNonMotorPolicyNo();
        this.commercialInsuranceEndTime = workorderDTO.getCommercialInsuranceEndTime();
        this.compulsoryInsuranceEndTime = workorderDTO.getCompulsoryInsuranceEndTime();
        this.nonMotorInsuranceEndTime = workorderDTO.getNonMotorInsuranceEndTime();
        this.insuranceMerchantId = workorderDTO.getInsuranceMerchantId();
        this.remark = workorderDTO.getRemark();
        this.ownerPhone = workorderDTO.getOwnerPhone();
        this.ownerIdNum = workorderDTO.getOwnerIdNum();
        this.ownerName = workorderDTO.getOwnerName();
        this.quotationNo = workorderDTO.getQuotationNo();
        this.commercialAmount = workorderDTO.getCommercialAmount();
        this.compulsoryAmount = workorderDTO.getCompulsoryAmount();
        this.vehicleAndTaxAmount = workorderDTO.getVehicleAndTaxAmount();
        this.nonMotorAmount = workorderDTO.getNonMotorAmount();
        this.nonMotorInsuranceName = workorderDTO.getNonMotorInsuranceName();
        this.nonMotorCoverageAmount = workorderDTO.getNonMotorCoverageAmount();
        this.upstreamComputeType = workorderDTO.getUpstreamComputeType();
        this.upstreamCommercialPercentage = workorderDTO.getUpstreamCommercialPercentage();
        this.upstreamCompulsoryPercentage = workorderDTO.getUpstreamCompulsoryPercentage();
        this.upstreamVehicleAndVesselTaxPercentage = workorderDTO.getUpstreamVehicleAndVesselTaxPercentage();
        this.upstreamNonMotorPercentage = workorderDTO.getUpstreamNonMotorPercentage();
        this.upstreamCommercialAmount = workorderDTO.getUpstreamCommercialAmount();
        this.upstreamCompulsoryAmount = workorderDTO.getUpstreamCompulsoryAmount();
        this.upstreamVehicleAndVesselTaxAmount = workorderDTO.getUpstreamVehicleAndVesselTaxAmount();
        this.upstreamNonMotorAmount = workorderDTO.getUpstreamNonMotorAmount();
        this.downstreamComputeType = workorderDTO.getDownstreamComputeType();
        this.downstreamCommercialPercentage = workorderDTO.getDownstreamCommercialPercentage();
        this.downstreamCompulsoryPercentage = workorderDTO.getDownstreamCompulsoryPercentage();
        this.downstreamVehicleAndVesselTaxPercentage = workorderDTO.getDownstreamVehicleAndVesselTaxPercentage();
        this.downstreamNonMotorPercentage = workorderDTO.getDownstreamNonMotorPercentage();
        this.downstreamCommercialAmount = workorderDTO.getDownstreamCommercialAmount();
        this.downstreamCompulsoryAmount = workorderDTO.getDownstreamCompulsoryAmount();
        this.downstreamVehicleAndVesselTaxAmount = workorderDTO.getDownstreamVehicleAndVesselTaxAmount();
        this.downstreamNonMotorAmount = workorderDTO.getDownstreamNonMotorAmount();
        this.quotationRemark = workorderDTO.getQuotationRemark();
        this.quotationFailedRemark = workorderDTO.getQuotationFailedRemark();
        this.requiredPayAmount = workorderDTO.getRequiredPayAmount();
        this.payName = workorderDTO.getPayName();
        this.payIdNum = workorderDTO.getPayIdNum();
        this.payBank = workorderDTO.getPayBank();
        this.payBankCardNum = workorderDTO.getPayBankCardNum();
        this.payRemark = workorderDTO.getPayRemark();
        this.payFailedRemark = workorderDTO.getPayFailedRemark();
        this.underwritingRemark = workorderDTO.getUnderwritingRemark();
        this.underwritingFailedRemark = workorderDTO.getUnderwritingFailedRemark();
        this.commercialPolicyNo = workorderDTO.getCommercialPolicyNo();
        this.compulsoryPolicyNo = workorderDTO.getCompulsoryPolicyNo();
        this.trackingNum = workorderDTO.getTrackingNum();
        this.logisticsCompany = workorderDTO.getLogisticsCompany();
        this.acceptInsuranceRemark = workorderDTO.getAcceptInsuranceRemark();
        this.acceptInsuranceFailedRemark = workorderDTO.getAcceptInsuranceFailedRemark();
        this.createTime = workorderDTO.getCreateTime();
        this.updateTime = workorderDTO.getUpdateTime();
        this.quotationTime = workorderDTO.getQuotationTime();
        this.underwritingTime = workorderDTO.getUnderwritingTime();
        this.finishTime = workorderDTO.getFinishTime();
        this.createBy = workorderDTO.getCreateBy();
        this.handleBy = workorderDTO.getHandleBy();
        this.status = workorderDTO.getStatus();
        this.remindStatus = workorderDTO.getRemindStatus();
        this.renewalStatusCycle = workorderDTO.getRenewalStatusCycle();
        this.renewalReminderDisabled = workorderDTO.getRenewalReminderDisabled();
        this.followUpRes = workorderDTO.getFollowUpRes();
    }

    /**
     * 按配置比例计算单项上下游费用。computeType 为 1 时先从含税保费中按 1.06 去税再乘百分比，
     * 其他类型直接按原金额乘比例；金额或比例缺失时返回 null，保留“尚未配置”的业务语义。
     * 去税计算先合并比例再除以 106，最终按费用字段的两位小数精度四舍五入，
     * 避免除以 1.06 产生无限循环小数，也避免中间结果过早舍入。
     */
    private BigDecimal percentageCompute(BigDecimal amount, BigDecimal percentage, Integer computeType){
        if(amount == null || percentage == null){
            return null;
        }
        if(computeType == 1){
            return amount.multiply(percentage).divide(new BigDecimal("106"), 2, RoundingMode.HALF_UP);
        }
        return amount.multiply(percentage.divide(new BigDecimal("100")));
    }

    /**
     * 为商业险、交强险、车船税和非车险补算上下游费用。仅在具体费用尚未手工填写时计算，
     * 因而不会覆盖人工调整；非车险主金额为空时也不生成对应渠道费用。
     */
    public void computeAmount(){
        if(upstreamCommercialAmount == null){
            upstreamCommercialAmount = percentageCompute(commercialAmount, upstreamCommercialPercentage, upstreamComputeType);
        }
        if(upstreamCompulsoryAmount == null){
            upstreamCompulsoryAmount = percentageCompute(compulsoryAmount, upstreamCompulsoryPercentage, upstreamComputeType);
        }
        if(upstreamVehicleAndVesselTaxAmount == null){
            upstreamVehicleAndVesselTaxAmount = percentageCompute(vehicleAndTaxAmount, upstreamVehicleAndVesselTaxPercentage, upstreamComputeType);
        }
        if(nonMotorAmount != null && upstreamNonMotorAmount == null){
            upstreamNonMotorAmount = percentageCompute(nonMotorAmount, upstreamNonMotorPercentage, upstreamComputeType);
        }
        if(downstreamCommercialAmount == null){
            downstreamCommercialAmount = percentageCompute(commercialAmount, downstreamCommercialPercentage, downstreamComputeType);
        }
        if(downstreamCompulsoryAmount == null){
            downstreamCompulsoryAmount = percentageCompute(compulsoryAmount, downstreamCompulsoryPercentage, downstreamComputeType);
        }
        if(downstreamVehicleAndVesselTaxAmount == null){
            downstreamVehicleAndVesselTaxAmount = percentageCompute(vehicleAndTaxAmount, downstreamVehicleAndVesselTaxPercentage, downstreamComputeType);
        }
        if(nonMotorAmount != null && downstreamNonMotorAmount == null){
            downstreamNonMotorAmount = percentageCompute(nonMotorAmount, downstreamNonMotorPercentage, downstreamComputeType);
        }
    }
}
