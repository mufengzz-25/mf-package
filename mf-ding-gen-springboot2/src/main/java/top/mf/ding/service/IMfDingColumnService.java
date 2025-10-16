package top.mf.ding.service;

import top.mf.ding.domain.MfDingColumn;
import top.mf.ding.domain.vo.MfDingColumnVo;
import top.mf.ding.domain.bo.MfDingColumnBo;
import top.mf.ding.domain.page.TableDataInfo;
import top.mf.ding.domain.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 字段信息Service接口
 *
 * @author Lion Li
 * @date Mon Oct 13 11:13:42 CST 2025
 */
public interface IMfDingColumnService {
    /**
     * 批量更新字段信息
     * @param list
     */
    public void batchUpdateData(List<MfDingColumnBo> list);
    /**
     * 查询字段信息
     */
    MfDingColumnVo queryById(Long id);

    /**
     * 查询字段信息列表
     */
    TableDataInfo<MfDingColumnVo> queryPageList(MfDingColumnBo bo, PageQuery pageQuery);

    /**
     * 查询字段信息列表
     */
    List<MfDingColumnVo> queryList(MfDingColumnBo bo);

    /**
     * 新增字段信息
     */
    Boolean insertByBo(MfDingColumnBo bo);

    /**
     * 修改字段信息
     */
    Boolean updateByBo(MfDingColumnBo bo);

    /**
     * 校验并批量删除字段信息信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
