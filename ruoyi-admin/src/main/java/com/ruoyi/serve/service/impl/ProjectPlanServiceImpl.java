package com.ruoyi.serve.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.serve.mapper.ProjectPlanMapper;
import com.ruoyi.serve.domain.ProjectPlan;
import com.ruoyi.serve.service.IProjectPlanService;

/**
 * 计划项目关联Service业务层处理
 *
 * @author ruoyi
 * @date 2026-07-09
 */
@Service
public class ProjectPlanServiceImpl implements IProjectPlanService
{
    @Autowired
    private ProjectPlanMapper projectPlanMapper;

    /**
     * 查询计划项目关联
     *
     * @param id 计划项目关联主键
     * @return 计划项目关联
     */
    @Override
    public ProjectPlan selectProjectPlanById(Long id)
    {
        return projectPlanMapper.selectProjectPlanById(id);
    }

    /**
     * 查询计划项目关联列表
     *
     * @param projectPlan 计划项目关联
     * @return 计划项目关联
     */
    @Override
    public List<ProjectPlan> selectProjectPlanList(ProjectPlan projectPlan)
    {
        return projectPlanMapper.selectProjectPlanList(projectPlan);
    }

    /**
     * 根据计划ID查询关联项目列表
     *
     * @param planId 计划ID
     * @return 计划项目关联
     */
    @Override
    public List<ProjectPlan> selectProjectPlanByPlanId(Long planId)
    {
        return projectPlanMapper.selectProjectPlanByPlanId(planId);
    }

    /**
     * 新增计划项目关联
     *
     * @param projectPlan 计划项目关联
     * @return 结果
     */
    @Override
    public int insertProjectPlan(ProjectPlan projectPlan)
    {
        projectPlan.setCreateTime(DateUtils.getNowDate());
        return projectPlanMapper.insertProjectPlan(projectPlan);
    }

    /**
     * 修改计划项目关联
     *
     * @param projectPlan 计划项目关联
     * @return 结果
     */
    @Override
    public int updateProjectPlan(ProjectPlan projectPlan)
    {
        return projectPlanMapper.updateProjectPlan(projectPlan);
    }

    /**
     * 批量删除计划项目关联
     *
     * @param ids 需要删除的计划项目关联主键
     * @return 结果
     */
    @Override
    public int deleteProjectPlanByIds(Long[] ids)
    {
        return projectPlanMapper.deleteProjectPlanByIds(ids);
    }

    /**
     * 删除计划项目关联信息
     *
     * @param id 计划项目关联主键
     * @return 结果
     */
    @Override
    public int deleteProjectPlanById(Long id)
    {
        return projectPlanMapper.deleteProjectPlanById(id);
    }
}
