package top.mf.generator.service;

import top.mf.generator.domain.vo.GenDictTypeVo;
import top.mf.generator.domain.vo.GenMenuVo;

import java.util.List;

public interface GenOtherService {
    /**
     * 获取菜单选择框列表
     */
    List<GenMenuVo> getGenMenu();
    /**
     * 获取字典选择框列表
     */
    List<GenDictTypeVo> getDictTypeList();
}
