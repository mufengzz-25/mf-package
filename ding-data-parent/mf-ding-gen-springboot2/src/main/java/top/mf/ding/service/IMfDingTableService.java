package top.mf.ding.service;

import top.mf.ding.domain.MfDingTable;
import top.mf.ding.domain.vo.MfDingTableVo;
import top.mf.ding.domain.bo.MfDingTableBo;
import top.mf.ding.domain.page.TableDataInfo;
import top.mf.ding.domain.page.PageQuery;

import java.util.Collection;
import java.util.List;

/**
 * 字段信息Service接口
 *
 * @author Lion Li
 * @date Sun Oct 12 15:17:03 CST 2025
 */
public interface IMfDingTableService {

    /**
     * 查询字段信息
     */
    MfDingTableVo queryById(Long id);

    /**
     * 查询字段信息列表
     */
    TableDataInfo<MfDingTableVo> queryPageList(MfDingTableBo bo, PageQuery pageQuery);

    /**
     * 查询字段信息列表
     */
    List<MfDingTableVo> queryList(MfDingTableBo bo);

    /**
     * 新增字段信息
     */
    Boolean insertByBo(MfDingTableBo bo);

    /**
     * 修改字段信息
     */
    Boolean updateByBo(MfDingTableBo bo);

    /**
     * 校验并批量删除字段信息信息
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);
}
