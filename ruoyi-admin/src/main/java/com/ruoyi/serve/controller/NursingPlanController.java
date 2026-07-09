package com.ruoyi.serve.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.serve.domain.NursingPlan;
import com.ruoyi.serve.domain.ProjectPlan;
import com.ruoyi.serve.service.INursingPlanService;
import com.ruoyi.serve.service.IProjectPlanService;

/**
 * 护理计划Controller
 *
 * @author ruoyi
 * @date 2026-07-09
 */
@Tag(name = "护理计划管理", description = "护理计划相关接口")
@RestController
@RequestMapping("/nursing/plan")
public class NursingPlanController extends BaseController
{
    @Autowired
    private INursingPlanService nursingPlanService;

    @Autowired
    private IProjectPlanService projectPlanService;

    /**
     * 查询护理计划列表
     */
    @Operation(summary = "查询护理计划列表", description = "分页查询护理计划列表")
    @Parameters({
        @Parameter(name = "planName", description = "计划名称（模糊搜索）", schema = @Schema(type = "string")),
        @Parameter(name = "status", description = "状态（0：禁用，1：启用）", schema = @Schema(type = "integer")),
        @Parameter(name = "pageNum", description = "页码（默认1）", schema = @Schema(type = "integer")),
        @Parameter(name = "pageSize", description = "每页条数（默认10）", schema = @Schema(type = "integer"))
    })
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = R.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:list')")
    @GetMapping("/list")
    public R<TableDataInfo> list(NursingPlan nursingPlan)
    {
        startPage();
        List<NursingPlan> list = nursingPlanService.selectNursingPlanList(nursingPlan);
        return R.ok(getDataTable(list));
    }

    /**
     * 导出护理计划列表
     */
    @Operation(summary = "导出护理计划列表", description = "导出护理计划到Excel文件")
    @PreAuthorize("@ss.hasPermi('nursing:plan:export')")
    @Log(title = "护理计划", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, NursingPlan nursingPlan)
    {
        List<NursingPlan> list = nursingPlanService.selectNursingPlanList(nursingPlan);
        ExcelUtil<NursingPlan> util = new ExcelUtil<>(NursingPlan.class);
        util.exportExcel(response, list, "护理计划数据");
    }

    /**
     * 获取护理计划详细信息
     */
    @Operation(summary = "获取护理计划详细信息", description = "根据计划ID获取护理计划详情")
    @Parameter(name = "id", description = "计划编号", required = true, schema = @Schema(type = "long"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(nursingPlanService.selectNursingPlanById(id));
    }

    /**
     * 查询所有护理计划（下拉框用）
     */
    @Operation(summary = "查询所有护理计划", description = "获取所有启用的护理计划，用于下拉框选择")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = R.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:list')")
    @GetMapping("/all")
    public R<List<NursingPlan>> all()
    {
        List<NursingPlan> list = nursingPlanService.selectNursingPlanAll();
        return R.ok(list);
    }

    /**
     * 新增护理计划
     */
    @Operation(summary = "新增护理计划", description = "创建新的护理计划")
    @Parameter(name = "nursingPlan", description = "护理计划信息", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:add')")
    @Log(title = "护理计划", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody NursingPlan nursingPlan)
    {
        if (nursingPlan.getPlanName() == null || nursingPlan.getPlanName().trim().isEmpty())
        {
            return error("计划名称不能为空");
        }
        return toAjax(nursingPlanService.insertNursingPlan(nursingPlan));
    }

    /**
     * 修改护理计划
     */
    @Operation(summary = "修改护理计划", description = "更新护理计划信息")
    @Parameter(name = "nursingPlan", description = "护理计划信息", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:edit')")
    @Log(title = "护理计划", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody NursingPlan nursingPlan)
    {
        if (nursingPlan.getPlanName() == null || nursingPlan.getPlanName().trim().isEmpty())
        {
            return error("计划名称不能为空");
        }
        return toAjax(nursingPlanService.updateNursingPlan(nursingPlan));
    }

    /**
     * 删除护理计划
     */
    @Operation(summary = "删除护理计划", description = "根据计划ID删除护理计划（支持批量删除）")
    @Parameter(name = "ids", description = "计划编号（多个用逗号分隔）", required = true, schema = @Schema(type = "array"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:remove')")
    @Log(title = "护理计划", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(nursingPlanService.deleteNursingPlanByIds(ids));
    }

    // ==================== 计划项目关联接口 ====================

    /**
     * 查询计划项目关联列表
     */
    @Operation(summary = "查询计划项目关联列表", description = "根据计划ID查询关联的护理项目")
    @Parameter(name = "planId", description = "计划ID", required = true, schema = @Schema(type = "long"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = R.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:list')")
    @GetMapping("/project/list")
    public R<List<ProjectPlan>> listProject(@RequestParam Long planId)
    {
        List<ProjectPlan> list = projectPlanService.selectProjectPlanByPlanId(planId);
        return R.ok(list);
    }

    /**
     * 新增计划项目关联
     */
    @Operation(summary = "新增计划项目关联", description = "添加护理项目到护理计划")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:add')")
    @Log(title = "计划项目关联", businessType = BusinessType.INSERT)
    @PostMapping("/project")
    public AjaxResult addProject(@RequestBody ProjectPlan projectPlan)
    {
        return toAjax(projectPlanService.insertProjectPlan(projectPlan));
    }

    /**
     * 修改计划项目关联
     */
    @Operation(summary = "修改计划项目关联", description = "更新计划项目关联信息")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:edit')")
    @Log(title = "计划项目关联", businessType = BusinessType.UPDATE)
    @PutMapping("/project")
    public AjaxResult editProject(@RequestBody ProjectPlan projectPlan)
    {
        return toAjax(projectPlanService.updateProjectPlan(projectPlan));
    }

    /**
     * 删除计划项目关联
     */
    @Operation(summary = "删除计划项目关联", description = "删除计划项目关联（支持批量删除）")
    @Parameter(name = "ids", description = "关联编号（多个用逗号分隔）", required = true, schema = @Schema(type = "array"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:plan:remove')")
    @Log(title = "计划项目关联", businessType = BusinessType.DELETE)
    @DeleteMapping("/project/{ids}")
    public AjaxResult removeProject(@PathVariable Long[] ids)
    {
        return toAjax(projectPlanService.deleteProjectPlanByIds(ids));
    }
}
