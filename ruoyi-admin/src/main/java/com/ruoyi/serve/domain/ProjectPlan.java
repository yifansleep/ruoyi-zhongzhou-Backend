package com.ruoyi.serve.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 计划项目关联对象 project_plan
 *
 * @author ruoyi
 * @date 2026-07-09
 */
@Schema(description = "计划项目关联信息")
public class ProjectPlan extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 编号 */
    @Schema(description = "关联编号")
    private Long id;

    /** 计划ID */
    @Excel(name = "计划ID")
    @Schema(description = "计划ID")
    private Long planId;

    /** 项目ID */
    @Excel(name = "项目ID")
    @Schema(description = "项目ID")
    private Long projectId;

    /** 计划执行时间（如：15:08:00） */
    @Excel(name = "计划执行时间")
    @Schema(description = "计划执行时间")
    private String executeTime;

    /** 执行周期（0：天，1：周，2：月） */
    @Excel(name = "执行周期", readConverterExp = "0=天,1=周,2=月")
    @Schema(description = "执行周期（0：天，1：周，2：月）")
    private Integer executeCycle;

    /** 执行频次 */
    @Excel(name = "执行频次")
    @Schema(description = "执行频次")
    private Integer executeFrequency;

    /** 备注 */
    @Excel(name = "备注")
    @Schema(description = "备注")
    private String remark;

    /** 项目名称（用于关联查询显示） */
    @Schema(description = "项目名称")
    private String projectName;

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setPlanId(Long planId)
    {
        this.planId = planId;
    }

    public Long getPlanId()
    {
        return planId;
    }

    public void setProjectId(Long projectId)
    {
        this.projectId = projectId;
    }

    public Long getProjectId()
    {
        return projectId;
    }

    public void setExecuteTime(String executeTime)
    {
        this.executeTime = executeTime;
    }

    public String getExecuteTime()
    {
        return executeTime;
    }

    public void setExecuteCycle(Integer executeCycle)
    {
        this.executeCycle = executeCycle;
    }

    public Integer getExecuteCycle()
    {
        return executeCycle;
    }

    public void setExecuteFrequency(Integer executeFrequency)
    {
        this.executeFrequency = executeFrequency;
    }

    public Integer getExecuteFrequency()
    {
        return executeFrequency;
    }

    public void setRemark(String remark)
    {
        this.remark = remark;
    }

    public String getRemark()
    {
        return remark;
    }

    public String getProjectName()
    {
        return projectName;
    }

    public void setProjectName(String projectName)
    {
        this.projectName = projectName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("planId", getPlanId())
            .append("projectId", getProjectId())
            .append("executeTime", getExecuteTime())
            .append("executeCycle", getExecuteCycle())
            .append("executeFrequency", getExecuteFrequency())
            .append("remark", getRemark())
            .append("projectName", getProjectName())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .toString();
    }
}
