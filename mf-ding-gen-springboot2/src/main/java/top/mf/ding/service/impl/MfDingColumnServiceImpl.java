package top.mf.ding.service.impl;
import cn.hutool.core.bean.BeanUtil;
import top.mf.ding.domain.page.TableDataInfo;
import top.mf.ding.domain.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.mf.ding.domain.bo.MfDingColumnBo;
import top.mf.ding.domain.vo.MfDingColumnVo;
import top.mf.ding.domain.MfDingColumn;
import top.mf.ding.mapper.MfDingColumnMapper;
import top.mf.ding.service.IMfDingColumnService;
import top.mf.ding.uitl.MybatisUtil;
import top.mf.ding.uitl.StringUtils;
import java.util.List;
import java.util.Map;
import java.util.Collection;




/**
 * 字段信息Service业务层处理
 *
 * @author Lion Li
 * @date Mon Oct 13 11:13:44 CST 2025
 */
//@RequiredArgsConstructor
@Service
public class MfDingColumnServiceImpl implements IMfDingColumnService {


    private  MfDingColumnMapper baseMapper= MybatisUtil.getMapper(MfDingColumnMapper.class);

    /**
     * 批量更新字段信息
     * @param list
     */
    public void batchUpdateData(List<MfDingColumnBo> list){
        List<MfDingColumn> mfDingColumns = BeanUtil.copyToList(list, MfDingColumn.class);
        baseMapper.updateBatchById( mfDingColumns);

    }


    /**
     * 查询字段信息
     */
    @Override
    public MfDingColumnVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询字段信息列表
     */
    @Override
    public TableDataInfo<MfDingColumnVo> queryPageList(MfDingColumnBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<MfDingColumn> lqw = buildQueryWrapper(bo);
        Page<MfDingColumnVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询字段信息列表
     */
    @Override
    public List<MfDingColumnVo> queryList(MfDingColumnBo bo) {
        LambdaQueryWrapper<MfDingColumn> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<MfDingColumn> buildQueryWrapper(MfDingColumnBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<MfDingColumn> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getComponentCh()), MfDingColumn::getComponentCh, bo.getComponentCh());
        lqw.eq(StringUtils.isNotBlank(bo.getComponentFieldId()), MfDingColumn::getComponentFieldId, bo.getComponentFieldId());
        lqw.like(StringUtils.isNotBlank(bo.getJavaFieldName()), MfDingColumn::getJavaFieldName, bo.getJavaFieldName());
        lqw.eq(StringUtils.isNotBlank(bo.getTableId()), MfDingColumn::getTableId, bo.getTableId());
        lqw.eq(bo.getParentId() != null, MfDingColumn::getParentId, bo.getParentId());
        return lqw;
    }

    /**
     * 新增字段信息
     */
    @Override
    public Boolean insertByBo(MfDingColumnBo bo) {
        MfDingColumn add = BeanUtil.toBean(bo, MfDingColumn.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改字段信息
     */
    @Override
    public Boolean updateByBo(MfDingColumnBo bo) {
        MfDingColumn update = BeanUtil.toBean(bo, MfDingColumn.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(MfDingColumn entity){
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 批量删除字段信息
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if(isValid){
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }

}
