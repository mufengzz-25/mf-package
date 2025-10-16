package top.mf.generator.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.*;
import top.mf.generator.domain.R;
import top.mf.generator.domain.bo.GenCodeBo;
import top.mf.generator.domain.dto.GenTemplateDto;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import top.mf.generator.domain.page.PageQuery;

import top.mf.generator.domain.vo.GenTemplateVo;
import top.mf.generator.domain.bo.GenTemplateBo;
import top.mf.generator.service.IGenTemplateService;
import top.mf.generator.domain.page.TableDataInfo;

/**
 * 代码生成器模板配置
 *
 * @author Lion Li
 * @date 2025-09-23
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/mf/tool/template")
public class GenTemplateController  {

    private final IGenTemplateService genTemplateService;

    /**
     * 查询代码生成器模板配置列表
     */
    @GetMapping("/list")
    public TableDataInfo<GenTemplateVo> list(GenTemplateBo bo, PageQuery pageQuery) {
        return genTemplateService.queryPageList(bo, pageQuery);
    }

    /**
     * 导出代码生成器模板配置列表
     */
    @PostMapping("/export")
    public void export(GenTemplateBo bo, HttpServletResponse response) {
        List<GenTemplateVo> list = genTemplateService.queryList(bo);
    }

    /**
     * 获取代码生成器模板配置详细信息
     *
     * @param id 主键
     */
    @GetMapping("/{id}")
    public R<GenTemplateVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(genTemplateService.queryById(id));
    }

    /**
     * 新增代码生成器模板配置
     */
    @PostMapping()
    public R<Void> add( @RequestBody GenTemplateBo bo) {

        return genTemplateService.insertByBo(bo)? R.ok() : R.fail();
    }

    /**
     * 修改代码生成器模板配置
     */
    @PutMapping()
    public R<Void> edit( @RequestBody GenTemplateBo bo) {
        return genTemplateService.updateByBo(bo)? R.ok() : R.fail();
    }

    /**
     * 删除代码生成器模板配置
     *
     * @param ids 主键串
     */
    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return genTemplateService.deleteWithValidByIds(java.util.Arrays.asList(ids), true)? R.ok() : R.fail();
    }

    /**
     * 更新实体类代码
     * @return
     */
    @GetMapping("/genTemplateDto")
    public R<GenTemplateDto> genTemplateDto(GenCodeBo genCodeBo){
        GenTemplateDto genTemplateDto = genTemplateService.genTemplateDto(genCodeBo);
        return R.ok(genTemplateDto);
    }
    /**
     * 检查文件是否存在
     * @param genCodeBo
     * @return
     */
    @GetMapping("/checkFileExist")
    public R<Boolean>  checkFileExist(GenCodeBo genCodeBo){
        Boolean b = genTemplateService.checkFileExist(genCodeBo);
        return R.ok(b);
    }

}
