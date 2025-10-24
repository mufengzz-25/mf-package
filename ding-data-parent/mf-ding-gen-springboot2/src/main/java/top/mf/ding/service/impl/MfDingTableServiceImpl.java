package top.mf.ding.service.impl;
import cn.hutool.core.bean.BeanUtil;
import top.mf.ding.domain.page.TableDataInfo;
import top.mf.ding.domain.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.mf.ding.domain.bo.MfDingTableBo;
import top.mf.ding.domain.vo.MfDingTableVo;
import top.mf.ding.domain.MfDingTable;
import top.mf.ding.mapper.MfDingTableMapper;
import top.mf.ding.service.IMfDingTableService;
import top.mf.ding.uitl.MybatisUtil;
import top.mf.ding.uitl.StringUtils;
import java.util.List;
import java.util.Map;
import java.util.Collection;




/**
 * 字段信息Service业务层处理
 *
 * @author Lion Li
 * @date Sun Oct 12 15:17:04 CST 2025
 */
//@RequiredArgsConstructor
@Service
public class MfDingTableServiceImpl implements IMfDingTableService {


    private  MfDingTableMapper baseMapper= MybatisUtil.getMapper(MfDingTableMapper.class);

    /**
     * 查询字段信息
     */
    @Override
    public MfDingTableVo queryById(Long id){
        return baseMapper.selectVoById(id);
    }

    /**
     * 查询字段信息列表
     */
    @Override
    public TableDataInfo<MfDingTableVo> queryPageList(MfDingTableBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<MfDingTable> lqw = buildQueryWrapper(bo);
        Page<MfDingTableVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询字段信息列表
     */
    @Override
    public List<MfDingTableVo> queryList(MfDingTableBo bo) {
        LambdaQueryWrapper<MfDingTable> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<MfDingTable> buildQueryWrapper(MfDingTableBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<MfDingTable> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getTableName()), MfDingTable::getTableName, bo.getTableName());
        lqw.eq(StringUtils.isNotBlank(bo.getAppKey()), MfDingTable::getAppKey, bo.getAppKey());
        lqw.eq(StringUtils.isNotBlank(bo.getAppSecret()), MfDingTable::getAppSecret, bo.getAppSecret());
        lqw.eq(StringUtils.isNotBlank(bo.getSystemToken()), MfDingTable::getSystemToken, bo.getSystemToken());
        lqw.eq(StringUtils.isNotBlank(bo.getFormid()), MfDingTable::getFormid, bo.getFormid());
        return lqw;
    }

    /**
     * 新增字段信息
     */
    @Override
    public Boolean insertByBo(MfDingTableBo bo) {
        MfDingTable add = BeanUtil.toBean(bo, MfDingTable.class);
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
    public Boolean updateByBo(MfDingTableBo bo) {
        MfDingTable update = BeanUtil.toBean(bo, MfDingTable.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(MfDingTable entity){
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
