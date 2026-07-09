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
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.serve.domain.NursingLevel;
import com.ruoyi.serve.service.INursingLevelService;

/**
 * 护理等级Controller
 *
 * @author ruoyi
 * @date 2026-07-09
 */
@Tag(name = "护理等级管理", description = "护理等级相关接口")
@RestController
@RequestMapping("/nursing/level")
public class NursingLevelController extends BaseController
{
    @Autowired
    private INursingLevelService nursingLevelService;

    /**
     * 查询护理等级列表
     */
    @Operation(summary = "查询护理等级列表", description = "分页查询护理等级列表，支持按名称、护理计划查询")
    @Parameters({
        @Parameter(name = "name", description = "等级名称（模糊搜索）", schema = @Schema(type = "string")),
        @Parameter(name = "planId", description = "护理计划ID", schema = @Schema(type = "long")),
        @Parameter(name = "fee", description = "收费标准", schema = @Schema(type = "number")),
        @Parameter(name = "status", description = "状态（0：禁用，1：启用）", schema = @Schema(type = "integer")),
        @Parameter(name = "pageNum", description = "页码（默认1）", schema = @Schema(type = "integer")),
        @Parameter(name = "pageSize", description = "每页条数（默认10）", schema = @Schema(type = "integer"))
    })
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = R.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:level:list')")
    @GetMapping("/list")
    public R<TableDataInfo> list(NursingLevel nursingLevel)
    {
        startPage();
        List<NursingLevel> list = nursingLevelService.selectNursingLevelList(nursingLevel);
        return R.ok(getDataTable(list));
    }

    /**
     * 导出护理等级列表
     */
    @Operation(summary = "导出护理等级列表", description = "导出护理等级到Excel文件")
    @PreAuthorize("@ss.hasPermi('nursing:level:export')")
    @Log(title = "护理等级", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, NursingLevel nursingLevel)
    {
        List<NursingLevel> list = nursingLevelService.selectNursingLevelList(nursingLevel);
        ExcelUtil<NursingLevel> util = new ExcelUtil<>(NursingLevel.class);
        util.exportExcel(response, list, "护理等级数据");
    }

    /**
     * 获取护理等级详细信息
     */
    @Operation(summary = "获取护理等级详细信息", description = "根据等级ID获取护理等级详情")
    @Parameter(name = "id", description = "等级编号", required = true, schema = @Schema(type = "long"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:level:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(nursingLevelService.selectNursingLevelById(id));
    }

    /**
     * 查询所有护理等级（下拉框用）
     */
    @Operation(summary = "查询所有护理等级", description = "获取所有启用的护理等级，用于下拉框选择")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = R.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:level:list')")
    @GetMapping("/listAll")
    public R<List<NursingLevel>> listAll()
    {
        List<NursingLevel> list = nursingLevelService.selectNursingLevelAll();
        return R.ok(list);
    }

    /**
     * 新增护理等级
     */
    @Operation(summary = "新增护理等级", description = "创建新的护理等级")
    @Parameter(name = "nursingLevel", description = "护理等级信息", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:level:add')")
    @Log(title = "护理等级", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody NursingLevel nursingLevel)
    {
        if (nursingLevel.getName() == null || nursingLevel.getName().trim().isEmpty())
        {
            return error("等级名称不能为空");
        }
        if (nursingLevel.getPlanId() == null)
        {
            return error("请选择关联的护理计划");
        }
        return toAjax(nursingLevelService.insertNursingLevel(nursingLevel));
    }

    /**
     * 修改护理等级
     */
    @Operation(summary = "修改护理等级", description = "更新护理等级信息")
    @Parameter(name = "nursingLevel", description = "护理等级信息", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:level:edit')")
    @Log(title = "护理等级", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody NursingLevel nursingLevel)
    {
        if (nursingLevel.getName() == null || nursingLevel.getName().trim().isEmpty())
        {
            return error("等级名称不能为空");
        }
        if (nursingLevel.getPlanId() == null)
        {
            return error("请选择关联的护理计划");
        }
        return toAjax(nursingLevelService.updateNursingLevel(nursingLevel));
    }

    /**
     * 删除护理等级
     */
    @Operation(summary = "删除护理等级", description = "根据等级ID删除护理等级（支持批量删除）")
    @Parameter(name = "ids", description = "等级编号（多个用逗号分隔）", required = true, schema = @Schema(type = "array"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功", content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('nursing:level:remove')")
    @Log(title = "护理等级", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(nursingLevelService.deleteNursingLevelByIds(ids));
    }
}
