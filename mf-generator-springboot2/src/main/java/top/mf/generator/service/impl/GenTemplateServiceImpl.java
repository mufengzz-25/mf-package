package top.mf.generator.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import lombok.SneakyThrows;
import org.apache.velocity.VelocityContext;

import top.mf.generator.domain.page.TableDataInfo;
import top.mf.generator.domain.page.PageQuery;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import top.mf.generator.domain.GenTable;
import top.mf.generator.domain.bo.GenCodeBo;
import top.mf.generator.domain.dto.GenTemplateDto;
import top.mf.generator.mapper.GenTableMapper;
import top.mf.generator.util.StringUtils;
import top.mf.generator.util.VelocityUtils;
import org.springframework.stereotype.Service;
import top.mf.generator.domain.bo.GenTemplateBo;
import top.mf.generator.domain.vo.GenTemplateVo;
import top.mf.generator.domain.GenTemplate;
import top.mf.generator.mapper.GenTemplateMapper;
import top.mf.generator.service.IGenTemplateService;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Collection;

/**
 * 代码生成器模板配置Service业务层处理
 *
 * @author Lion Li
 * @date 2025-09-23
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class GenTemplateServiceImpl implements IGenTemplateService {

    private final GenTemplateMapper baseMapper;
    private final GenTableMapper genTableMapper;
    private final IdentifierGenerator identifierGenerator;

    /**
     * 检查文件是否存在
     * @param genCodeBo
     * @return
     */
    public Boolean checkFileExist(GenCodeBo genCodeBo){
        GenTable genTable = genTableMapper.selectById(genCodeBo.getTableId());
        GenTemplate genTemplate = baseMapper.selectById(genCodeBo.getTemplateId());
        String path = VelocityUtils.getPath(genTable, genTemplate, genCodeBo.getModulePath(), genCodeBo.getFrontEndPath());
        File file = new File(path);
        return file.exists();
    }



    public GenTemplateDto genTemplateDto(GenCodeBo genCodeBo) {
        List<GenTemplateDto> genTemplateDtoList = new ArrayList<>();        // 查询表信息
        GenTable table = genTableMapper.selectGenTableById(genCodeBo.getTableId());
        List<Long> menuIds = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            menuIds.add(identifierGenerator.nextId(null).longValue());
        }
        table.setMenuIds(menuIds);
        // 设置主键列信息
//        setPkColumn(table);
//        VelocityInitializer.initVelocity();

        VelocityContext context = VelocityUtils.prepareContext(table);

        // 获取模板列表
//        List<String> templates = VelocityUtils.getTemplateList(table.getTplCategory());
        GenTemplate genTemplate = baseMapper.selectById(genCodeBo.getTemplateId());
        String s=null;
        if (genCodeBo.isHasUpdate()) {
            String path = VelocityUtils.getPath(table, genTemplate, genCodeBo.getModulePath(), genCodeBo.getFrontEndPath());
            s = VelocityUtils.genCodeToUpdate(genTemplate, context, table,path);
        } else {
            s = VelocityUtils.genCodeSimple(genTemplate, context);
        }

        GenTemplateDto genTemplateDto = BeanUtil.copyProperties(genTemplate, GenTemplateDto.class);
        genTemplateDto.setCodeStr(s);
        genTemplateDtoList.add(genTemplateDto);
//            dataMap.put(genTemplate.getTemplateEn(), s);

//        for (String template : templates) {
//            // 渲染模板
//            StringWriter sw = new StringWriter();
//            Template tpl = Velocity.getTemplate(template, Constants.UTF8);
//            tpl.merge(context, sw);
//            dataMap.put(template, sw.toString());
//        }
        return genTemplateDto;
    }


    /**
     * 查询代码生成器模板配置
     *
     * @param id 主键
     * @return 代码生成器模板配置
     */
    @Override
    public GenTemplateVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    /**
     * 分页查询代码生成器模板配置列表
     *
     * @param bo        查询条件
     * @param pageQuery 分页参数
     * @return 代码生成器模板配置分页列表
     */
    @Override
    public TableDataInfo<GenTemplateVo> queryPageList(GenTemplateBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GenTemplate> lqw = buildQueryWrapper(bo);
        Page<GenTemplateVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    /**
     * 查询符合条件的代码生成器模板配置列表
     *
     * @param bo 查询条件
     * @return 代码生成器模板配置列表
     */
    @Override
    public List<GenTemplateVo> queryList(GenTemplateBo bo) {
        LambdaQueryWrapper<GenTemplate> lqw = buildQueryWrapper(bo);
        return baseMapper.selectVoList(lqw);
    }

    private LambdaQueryWrapper<GenTemplate> buildQueryWrapper(GenTemplateBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GenTemplate> lqw = Wrappers.lambdaQuery();
        lqw.orderByAsc(GenTemplate::getId);
        lqw.eq(StringUtils.isNotBlank(bo.getTemplateEn()), GenTemplate::getTemplateEn, bo.getTemplateEn());
        lqw.eq(StringUtils.isNotBlank(bo.getTemplateCh()), GenTemplate::getTemplateCh, bo.getTemplateCh());
//        lqw.eq(StringUtils.isNotBlank(bo.getTemplateFile()), GenTemplate::getTemplateFile, bo.getTemplateFile());
        lqw.eq(StringUtils.isNotBlank(bo.getDataType()), GenTemplate::getDataType, bo.getDataType());
        lqw.eq(StringUtils.isNotBlank(bo.getCodePath()), GenTemplate::getCodePath, bo.getCodePath());
        lqw.eq(bo.getHasEntity() != null, GenTemplate::getHasEntity, bo.getHasEntity());
        lqw.eq(StringUtils.isNotBlank(bo.getEntityFieldTemplate()), GenTemplate::getEntityFieldTemplate, bo.getEntityFieldTemplate());
        return lqw;
    }

    /**
     * 新增代码生成器模板配置
     *
     * @param bo 代码生成器模板配置
     * @return 是否新增成功
     */
    @SneakyThrows
    @Override
    public Boolean insertByBo(GenTemplateBo bo) {
        GenTemplate add = BeanUtil.copyProperties(bo, GenTemplate.class);
//        GenTemplate add = MapstructUtils.convert(bo, GenTemplate.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    /**
     * 修改代码生成器模板配置
     *
     * @param bo 代码生成器模板配置
     * @return 是否修改成功
     */
    @SneakyThrows
    @Override
    public Boolean updateByBo(GenTemplateBo bo) {
        GenTemplate update = BeanUtil.copyProperties(bo, GenTemplate.class);

//        GenTemplate update = MapstructUtils.convert(bo, GenTemplate.class);

        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    /**
     * 保存前的数据校验
     */
    private void validEntityBeforeSave(GenTemplate entity) {
        //TODO 做一些数据校验,如唯一约束
    }

    /**
     * 校验并批量删除代码生成器模板配置信息
     *
     * @param ids     待删除的主键集合
     * @param isValid 是否进行有效性校验
     * @return 是否删除成功
     */
    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            //TODO 做一些业务上的校验,判断是否需要校验
        }
        return baseMapper.deleteBatchIds(ids) > 0;
    }
}
