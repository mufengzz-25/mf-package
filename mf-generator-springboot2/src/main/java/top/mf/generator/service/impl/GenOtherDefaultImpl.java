package top.mf.generator.service.impl;

import top.mf.generator.domain.vo.GenDictTypeVo;
import top.mf.generator.domain.vo.GenMenuVo;
import top.mf.generator.service.GenOtherService;

import java.util.ArrayList;
import java.util.List;

public class GenOtherDefaultImpl implements GenOtherService {
    @Override
    public List<GenMenuVo> getGenMenu() {
        return new ArrayList<>();
    }
    public List<GenDictTypeVo> getDictTypeList() {
        return new ArrayList<>();
    }
}
