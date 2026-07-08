package com.ruoyi.serve.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.serve.domain.NursingProject;
import com.ruoyi.serve.service.INursingProjectService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.ruoyi.common.core.domain.R;

/**
 * 护理项目Controller
 *
 * @author ruoyi
 * @date 2026-07-06
 */
@Tag(name = "护理项目管理", description = "护理项目相关接口")
@RestController
@RequestMapping("/serve/project")
public class NursingProjectController extends BaseController
{
    @Autowired
    private INursingProjectService nursingProjectService;

    /**
     * 查询护理项目列表
     */
    @Operation(summary = "查询护理项目列表", description = "分页查询护理项目列表，支持按名称模糊搜索")
    @Parameters({
        @Parameter(name = "id", description = "项目编号", schema = @Schema(type = "long")),
        @Parameter(name = "name", description = "项目名称（模糊搜索）", schema = @Schema(type = "string")),
        @Parameter(name = "orderNo", description = "排序号", schema = @Schema(type = "integer")),
        @Parameter(name = "unit", description = "单位", schema = @Schema(type = "string")),
        @Parameter(name = "price", description = "价格", schema = @Schema(type = "number")),
        @Parameter(name = "status", description = "状态（0：禁用，1：启用）", schema = @Schema(type = "integer")),
        @Parameter(name = "pageNum", description = "页码（默认1）", schema = @Schema(type = "integer")),
        @Parameter(name = "pageSize", description = "每页条数（默认10）", schema = @Schema(type = "integer"))
    })
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功",
            content = @Content(schema = @Schema(implementation = R.class)))
    })
    @PreAuthorize("@ss.hasPermi('serve:project:list')")
    @GetMapping("/list")
    public R<TableDataInfo> list(NursingProject nursingProject)
    {
        startPage();
        List<NursingProject> list = nursingProjectService.selectNursingProjectList(nursingProject);
        return R.ok(getDataTable(list));
    }

    /**
     * 导出护理项目列表
     */
    @Operation(summary = "导出护理项目列表", description = "导出护理项目到Excel文件")
    @Parameters({
        @Parameter(name = "id", description = "项目编号", schema = @Schema(type = "long")),
        @Parameter(name = "name", description = "项目名称", schema = @Schema(type = "string")),
        @Parameter(name = "status", description = "状态（0：禁用，1：启用）", schema = @Schema(type = "integer"))
    })
    @PreAuthorize("@ss.hasPermi('serve:project:export')")
    @Log(title = "护理项目", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, NursingProject nursingProject)
    {
        List<NursingProject> list = nursingProjectService.selectNursingProjectList(nursingProject);
        ExcelUtil<NursingProject> util = new ExcelUtil<NursingProject>(NursingProject.class);
        util.exportExcel(response, list, "护理项目数据");
    }

    /**
     * 获取护理项目详细信息
     */
    @Operation(summary = "获取护理项目详细信息", description = "根据项目ID获取护理项目详情")
    @Parameter(name = "id", description = "项目编号", required = true, schema = @Schema(type = "long"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功",
            content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('serve:project:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(nursingProjectService.selectNursingProjectById(id));
    }

    /**
     * 新增护理项目
     */
    @Operation(summary = "新增护理项目", description = "创建新的护理项目")
    @Parameter(name = "nursingProject", description = "护理项目信息", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功",
            content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('serve:project:add')")
    @Log(title = "护理项目", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody NursingProject nursingProject)
    {
        return toAjax(nursingProjectService.insertNursingProject(nursingProject));
    }

    /**
     * 修改护理项目
     */
    @Operation(summary = "修改护理项目", description = "更新护理项目信息")
    @Parameter(name = "nursingProject", description = "护理项目信息", required = true)
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功",
            content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('serve:project:edit')")
    @Log(title = "护理项目", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody NursingProject nursingProject)
    {
        return toAjax(nursingProjectService.updateNursingProject(nursingProject));
    }

    /**
     * 删除护理项目
     */
    @Operation(summary = "删除护理项目", description = "根据项目ID删除护理项目（支持批量删除）")
    @Parameter(name = "ids", description = "项目编号（多个用逗号分隔）", required = true, schema = @Schema(type = "array", example = "[1, 2, 3]"))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "请求成功",
            content = @Content(schema = @Schema(implementation = AjaxResult.class)))
    })
    @PreAuthorize("@ss.hasPermi('serve:project:remove')")
    @Log(title = "护理项目", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(nursingProjectService.deleteNursingProjectByIds(ids));
    }
}
