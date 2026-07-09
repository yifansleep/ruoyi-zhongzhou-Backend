package com.ruoyi.serve.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 护理计划对象 nursing_plan
 *
 * @author ruoyi
 * @date 2026-07-09
 */
@Schema(description = "护理计划信息")
public class NursingPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 编号 */
    @Schema(description = "计划编号")
    private Long id;

    /** 计划名称 */
    @Excel(name = "计划名称")
    @Schema(description = "计划名称")
    private String planName;

    /** 排序号 */
    @Excel(name = "排序号")
    @Schema(description = "排序号")
    private Integer sortNo;

    /** 状态（0：禁用，1：启用） */
    @Excel(name = "状态", readConverterExp = "0=禁用,1=启用")
    @Schema(description = "状态（0：禁用，1：启用）")
    private Integer status;

    /** 备注 */
    @Excel(name = "备注")
    @Schema(description = "备注")
    private String remark;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setPlanName(String planName)
    {
        this.planName = planName;
    }

    public String getPlanName()
    {
        return planName;
    }

    public void setSortNo(Integer sortNo)
    {
        this.sortNo = sortNo;
    }

    public Integer getSortNo()
    {
        return sortNo;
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

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("planName", getPlanName())
            .append("sortNo", getSortNo())
            .append("status", getStatus())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
