package top.mf.generator.service;


import top.mf.generator.domain.ModuleInfo;
import top.mf.generator.domain.R;
import top.mf.generator.service.impl.OtherServiceImpl;

import java.util.List;

public interface OtherService {
    public R<List<ModuleInfo>> getModuleTree();
    /**
     * 获取模块树状结构
     *
     * @return 模块树状结构
     */
    public R<List<OtherServiceImpl.PackageNode>> getPackageTree(String modulePath);
}
