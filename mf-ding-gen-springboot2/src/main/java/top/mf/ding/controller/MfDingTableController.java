package top.mf.ding.controller;

import java.util.List;
import java.util.Arrays;

import lombok.RequiredArgsConstructor;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.*;
import javax.websocket.server.PathParam;

import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import top.mf.ding.domain.page.PageQuery;
import top.mf.ding.domain.R;
import top.mf.ding.domain.vo.MfDingTableVo;
import top.mf.ding.domain.bo.MfDingTableBo;
import top.mf.ding.service.DingTemplateExcelService;
import top.mf.ding.service.IMfDingTableService;
import top.mf.ding.domain.page.TableDataInfo;

/**
 * 字段信息
 *
 * @author Lion Li
 * @date Sun Oct 12 15:16:59 CST 2025
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/mfDingGen/dingTable")
public class MfDingTableController {

    private final IMfDingTableService iMfDingTableService;
    private final DingTemplateExcelService dingTemplateExcelService;

    /**
     * 查询字段信息列表
     */

    @GetMapping("/list")
    public TableDataInfo<MfDingTableVo> list(MfDingTableBo bo, PageQuery pageQuery) {
        return iMfDingTableService.queryPageList(bo, pageQuery);
    }


    /**
     * 获取字段信息详细信息
     *
     * @param id 主键
     */

    @GetMapping("/{id}")
    public R<MfDingTableVo> getInfo(@NotNull(message = "主键不能为空")
                                    @PathVariable Long id) {
        return R.ok(iMfDingTableService.queryById(id));
    }

    /**
     * 新增字段信息
     */

    @PostMapping()
    public R<Void> add(@RequestBody MfDingTableBo bo) {
        return iMfDingTableService.insertByBo(bo) ? R.ok() : R.fail();
    }

    /**
     * 修改字段信息
     */

    @PutMapping()
    public R<Void> edit(@RequestBody MfDingTableBo bo) {
        return iMfDingTableService.updateByBo(bo) ? R.ok() : R.fail();
    }

    /**
     * 删除字段信息
     *
     * @param ids 主键串
     */

    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return iMfDingTableService.deleteWithValidByIds(Arrays.asList(ids), true) ? R.ok() : R.fail();
    }

    /**
     * 更新字段数据
     *
     * @param tableId
     * @return
     */
    @GetMapping("/updateColumn")
    public R<Void> updateColumn(Long tableId) {
        dingTemplateExcelService.headerExcelAndChildrenAndTableName(tableId);
        return R.ok();
    }

    /**
     * s生成java类
     *
     * @param tableId
     */
    @PostMapping("/genCode/{tableId}")
    public R<Void> genJava(@PathParam("tableId") Long tableId, HttpServletResponse response) {
        dingTemplateExcelService.genJava(tableId, response);
        return R.ok();
    }
}
