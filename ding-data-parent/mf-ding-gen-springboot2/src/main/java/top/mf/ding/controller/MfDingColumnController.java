package top.mf.ding.controller;

import java.util.List;
import java.util.Arrays;

import lombok.RequiredArgsConstructor;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.*;

import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
import top.mf.ding.domain.page.PageQuery;
import top.mf.ding.domain.R;
import top.mf.ding.domain.vo.MfDingColumnVo;
import top.mf.ding.domain.bo.MfDingColumnBo;
import top.mf.ding.service.IMfDingColumnService;
import top.mf.ding.domain.page.TableDataInfo;

/**
 * 字段信息
 *
 * @author Lion Li
 *
 * @date Mon Oct 13 11:13:40 CST 2025
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/mfDingGen/dingColumn")
public class MfDingColumnController  {

    private final IMfDingColumnService iMfDingColumnService;


    /**
     * 批量更新字段信息
     * @param list
     */
    @PostMapping("batchUpdateData")
    public R<Void> batchUpdateData(@RequestBody List<MfDingColumnBo> list){
        iMfDingColumnService.batchUpdateData(list);
        return R.ok();
    }
    /**
     * 查询字段信息列表
     */

    @GetMapping("/list")
    public TableDataInfo<MfDingColumnVo> list(MfDingColumnBo bo, PageQuery pageQuery) {
        return iMfDingColumnService.queryPageList(bo, pageQuery);
    }



    /**
     * 获取字段信息详细信息
     *
     * @param id 主键
     */

    @GetMapping("/{id}")
    public R<MfDingColumnVo> getInfo(@NotNull(message = "主键不能为空")
                                     @PathVariable Long id) {
        return R.ok(iMfDingColumnService.queryById(id));
    }

    /**
     * 新增字段信息
     */

    @PostMapping()
    public R<Void> add( @RequestBody MfDingColumnBo bo) {
        return iMfDingColumnService.insertByBo(bo)? R.ok():R.fail();
    }

    /**
     * 修改字段信息
     */

    @PutMapping()
    public R<Void> edit( @RequestBody MfDingColumnBo bo) {
        return iMfDingColumnService.updateByBo(bo)? R.ok():R.fail();
    }

    /**
     * 删除字段信息
     *
     * @param ids 主键串
     */

    @DeleteMapping("/{ids}")
    public R<Void> remove(@NotEmpty(message = "主键不能为空")
                          @PathVariable Long[] ids) {
        return iMfDingColumnService.deleteWithValidByIds(Arrays.asList(ids),true)? R.ok():R.fail();
    }
}
