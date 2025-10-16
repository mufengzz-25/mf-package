package top.mf.generator.controller;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.IoUtil;
import javax.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import top.mf.generator.domain.R;
import top.mf.generator.domain.page.PageQuery;
import top.mf.generator.domain.page.TableDataInfo;

import top.mf.generator.domain.CustomGenCodeBo;
import top.mf.generator.domain.GenTable;
import top.mf.generator.domain.GenTableColumn;
import top.mf.generator.domain.bo.GenCodeBo;
import top.mf.generator.domain.dto.GenTemplateDto;
import top.mf.generator.helper.DataBaseHelper;
import top.mf.generator.mapper.GenTableMapper;
import top.mf.generator.service.impl.CodeGenService;
import top.mf.generator.service.impl.CustomGenTableServiceImpl;
import top.mf.generator.service.impl.GenTableServiceImpl;
import top.mf.generator.service.IGenTableService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

/**
 * 代码生成 操作处理
 *
 * @author Lion Li
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/mf/tool/gen")
public class GenController {

    private final IGenTableService genTableService;
    private final GenTableServiceImpl genTableServiceImpl;
    private final GenTableMapper genTableMapper;
    private final CustomGenTableServiceImpl customGenTableService;
    private final CodeGenService codeGenService;

//    @RequestMapping("index")
//    public String forward() {
//        return "forward:/index.html";
//    }

    /**
     * 查询代码生成列表
     */
    @GetMapping("/list")
    public TableDataInfo<GenTable> genList(GenTable genTable, PageQuery pageQuery) {
        return genTableService.selectPageGenTableList(genTable, pageQuery);
    }

    /**
     * 修改代码生成业务
     *
     * @param tableId 表ID
     */
    @GetMapping(value = "/{tableId}")

    public R<Map<String, Object>> getInfo(@PathVariable Long tableId) {
        GenTable table = genTableService.selectGenTableById(tableId);
        List<GenTable> tables = genTableService.selectGenTableAll();
        List<GenTableColumn> list = genTableService.selectGenTableColumnListByTableId(tableId);
        Map<String, Object> map = new HashMap<>(3);
        map.put("info", table);
        map.put("rows", list);
        map.put("tables", tables);
        return R.ok(map);
    }

    /**
     * 查询数据库列表
     */
    @GetMapping("/db/list")
    public TableDataInfo<GenTable> dataList(GenTable genTable, PageQuery pageQuery) {
        return genTableService.selectPageDbTableList(genTable, pageQuery);
    }

    /**
     * 查询数据表字段列表
     *
     * @param tableId 表ID
     */
    @GetMapping(value = "/column/{tableId}")
    public TableDataInfo<GenTableColumn> columnList(@PathVariable("tableId") Long tableId) {
        List<GenTableColumn> list = genTableService.selectGenTableColumnListByTableId(tableId);
        return TableDataInfo.build(list);
    }

    /**
     * 导入表结构（保存）
     *
     * @param tables 表名串
     */
    @PostMapping("/importTable")
    public R<Void> importTableSave(String tables, String dataName) {
        String[] tableNames = Convert.toStrArray(tables);
        // 查询表信息
        List<GenTable> tableList = genTableService.selectDbTableListByNames(tableNames, dataName);
        genTableService.importGenTable(tableList, dataName);
        return R.ok();
    }

    /**
     * 修改保存代码生成业务
     */
    @PutMapping
    public R<Void> editSave(@Validated @RequestBody GenTable genTable) {
        genTableService.validateEdit(genTable);
        genTableService.updateGenTable(genTable);
        return R.ok();
    }

    /**
     * 更新前端地址
     * @param tableId
     * @param frontendPath
     * @return
     */
    @GetMapping("/updateFrontendPath")
    public R<Void> updateFrontendPath(Long tableId, String frontEndPath){
        genTableService.updateFrontendPath(tableId, frontEndPath);
        return R.ok();
    }
    /**
     * 删除代码生成
     *
     * @param tableIds 表ID串
     */
    @DeleteMapping("/{tableIds}")
    public R<Void> remove(@PathVariable Long[] tableIds) {
        genTableService.deleteGenTableByIds(tableIds);
        return R.ok();
    }

    /**
     * 预览代码
     *
     * @param tableId 表ID
     */
    @GetMapping("/preview/{tableId}")
    public R<List<GenTemplateDto>> preview(@PathVariable("tableId") Long tableId) throws IOException {
        List<GenTemplateDto> dataMap = genTableService.previewCode(tableId);
        return R.ok(dataMap);
    }

    /**
     * 生成代码（下载方式）
     *
     * @param tableId 表ID
     */
    @GetMapping("/download/{tableId}")
    public void download(HttpServletResponse response, @PathVariable("tableId") Long tableId) throws IOException {
        byte[] data = genTableService.downloadCode(tableId);
        genCode(response, data);
    }

    /**
     * 生成代码（自定义路径）
     *
     * @param tableId 表ID
     */
    @GetMapping("/genCode/{tableId}")
    public R<Void> genCode(@PathVariable("tableId") Long tableId) {
        genTableServiceImpl.generatorCode(tableId);
        return R.ok();
    }

    /**
     * 同步数据库
     *
     * @param tableId 表ID
     */
    @GetMapping("/synchDb/{tableId}")
    public R<Void> synchDb(@PathVariable("tableId") Long tableId) {
        genTableService.synchDb(tableId);
        return R.ok();
    }

    /**
     * 批量生成代码
     *
     * @param tableIdStr 表ID串
     */
    @GetMapping("/batchGenCode")
    public void batchGenCode(HttpServletResponse response, String tableIdStr) throws IOException {
        String[] tableIds = Convert.toStrArray(tableIdStr);
        byte[] data = genTableService.downloadCode(tableIds);
        genCode(response, data);
    }

    /**
     * 生成zip文件
     */
    private void genCode(HttpServletResponse response, byte[] data) throws IOException {
        response.reset();
        response.addHeader("Access-Control-Allow-Origin", "*");
        response.addHeader("Access-Control-Expose-Headers", "Content-Disposition");
        response.setHeader("Content-Disposition", "attachment; filename=\"ruoyi.zip\"");
        response.addHeader("Content-Length", "" + data.length);
        response.setContentType("application/octet-stream; charset=UTF-8");
        IoUtil.write(response.getOutputStream(), false, data);
    }

    /**
     * 查询数据源名称列表
     */
    @GetMapping(value = "/getDataNames")
    public R<Object> getCurrentDataSourceNameList() {
        return R.ok(DataBaseHelper.getDataSourceNameList());
    }

    /**
     * 自定义生成代码
     *
     * @return
     */
    @PostMapping("/customGenCode")
    public R<Void> customGenCode(@RequestBody CustomGenCodeBo customGenCodeBo) {
        GenTable genTable = genTableMapper.selectById(customGenCodeBo.getTableId());
        genTable.setCustomGenCode(customGenCodeBo);
        genTableMapper.updateById(genTable);
        customGenTableService.customGenCode(customGenCodeBo);
        return R.ok();
    }

    /**
     * 获取模板列表
     *
     * @param tableId
     */
    @GetMapping("/getTemplateList")
    public R<List<String>> getTemplateList(Long tableId) {
        List<String> templateList = genTableService.getTemplateList(tableId);
        return R.ok(templateList);
    }
    /**
     * 生成一个模版的代码
     * @param genCodeBo
     */

    @PostMapping("/genCodeSingle")
    public R<Void> genCodeSingle(GenCodeBo genCodeBo){
        codeGenService.genCode(genCodeBo);
        return R.ok();
    }
}
