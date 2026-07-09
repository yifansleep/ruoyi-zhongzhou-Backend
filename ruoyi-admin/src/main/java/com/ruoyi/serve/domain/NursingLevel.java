package com.ruoyi.serve.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 护理等级对象 nursing_level
 *
 * @author ruoyi
 * @date 2026-07-09
 */
@Schema(description = "护理等级信息")
public class NursingLevel extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 编号 */
    @Schema(description = "等级编号")
    private Long id;

    /** 等级名称 */
    @Excel(name = "等级名称")
    @Schema(description = "等级名称")
    private String name;

    /** 关联护理计划ID */
    @Excel(name = "护理计划ID")
    @Schema(description = "关联护理计划ID")
    private Long planId;

    /** 收费标准（元） */
    @Excel(name = "收费标准（元）")
    @Schema(description = "收费标准（元）")
    private BigDecimal fee;

    /** 等级描述 */
    @Excel(name = "等级描述")
    @Schema(description = "等级描述")
    private String description;

    /** 状态（0：禁用，1：启用） */
    @Excel(name = "状态", readConverterExp = "0=禁用,1=启用")
    @Schema(description = "状态（0：禁用，1：启用）")
    private Integer status;

    /** 备注 */
    @Excel(name = "备注")
    @Schema(description = "备注")
    private String remark;

    /** 护理计划名称（用于关联查询显示） */
    @Schema(description = "护理计划名称")
    private String planName;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getName()
    {
        return name;
    }

    public void setPlanId(Long planId)
    {
        this.planId = planId;
    }

    public Long getPlanId()
    {
        return planId;
    }

    public void setFee(BigDecimal fee)
    {
        this.fee = fee;
    }

    public BigDecimal getFee()
    {
        return fee;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public String getDescription()
    {
        return description;
    }

    public void setStatus(Integer status)
    {
        this.status = status;
    }

    public Integer getStatus()
    {
        return status;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getRemark()
    {
        return remark;
    }

    public String getPlanName()
    {
        return planName;
    }

    public void setPlanName(String planName)
    {
        this.planName = planName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("name", getName())
            .append("planId", getPlanId())
            .append("fee", getFee())
            .append("description", getDescription())
            .append("status", getStatus())
            .append("remark", getRemark())
            .append("planName", getPlanName())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
