package com.ruoyi.serve.mapper;

import java.util.List;
import com.ruoyi.serve.domain.ProjectPlan;

/**
 * 计划项目关联Mapper接口
 *
 * @author ruoyi
 * @date 2026-07-09
 */
public interface ProjectPlanMapper
{
    /**
     * 查询计划项目关联
     *
     * @param id 计划项目关联主键
     * @return 计划项目关联
     */
    public ProjectPlan selectProjectPlanById(Long id);

    /**
     * 查询计划项目关联列表
     *
     * @param projectPlan 计划项目关联
     * @return 计划项目关联集合
     */
    public List<ProjectPlan> selectProjectPlanList(ProjectPlan projectPlan);

    /**
     * 根据计划ID查询关联项目列表
     *
     * @param planId 计划ID
     * @return 计划项目关联集合
     */
    public List<ProjectPlan> selectProjectPlanByPlanId(Long planId);

    /**
     * 新增计划项目关联
     *
     * @param projectPlan 计划项目关联
     * @return 结果
     */
    public int insertProjectPlan(ProjectPlan projectPlan);

    /**
     * 修改计划项目关联
     *
     * @param projectPlan 计划项目关联
     * @return 结果
     */
    public int updateProjectPlan(ProjectPlan projectPlan);

    /**
     * 删除计划项目关联
     *
     * @param id 计划项目关联主键
     * @return 结果
     */
    public int deleteProjectPlanById(Long id);

    /**
     * 批量删除计划项目关联
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteProjectPlanByIds(Long[] ids);

    /**
     * 根据计划ID删除关联项目
     *
     * @param planId 计划ID
     * @return 结果
     */
    public int deleteProjectPlanByPlanId(Long planId);
}
