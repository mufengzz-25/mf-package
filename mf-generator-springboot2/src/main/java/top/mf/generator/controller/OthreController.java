package top.mf.generator.controller;

import javax.annotation.Resource;

import top.mf.generator.domain.vo.GenDictTypeVo;
import top.mf.generator.domain.vo.GenMenuVo;
import top.mf.generator.domain.ModuleInfo;
import top.mf.generator.domain.R;
import top.mf.generator.service.GenOtherService;
import top.mf.generator.service.OtherService;
import top.mf.generator.service.impl.OtherServiceImpl;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 其他方法
 */
@RestController
@RequestMapping("/mf/tool/other")
public class OthreController {
    @Resource
    private OtherService otherService;
    @Resource
    private GenOtherService genOtherService;
    @GetMapping("/list")
    public R<List<GenMenuVo>> list() {
        List<GenMenuVo> genMenu = genOtherService.getGenMenu();
        return R.ok(genMenu);
    }


    /**
     * 获取字典选择框列表
     */
    @GetMapping("/optionselect")
    public R<List<GenDictTypeVo>> optionselect() {
        List<GenDictTypeVo> dictTypeList = genOtherService.getDictTypeList();
        return R.ok(dictTypeList);
    }
    /**
     * 获取Maven模块树结构
     *
     * @return 模块树结构数据
     */
    @GetMapping("/getModuleTree")
    public R<List<ModuleInfo>> getModuleTree(){
        return otherService.getModuleTree();
    }
    /**
     * 获取模块树状结构
     *
     * @return 模块树状结构
     */
    @GetMapping("/getPackageTree")

    public R<List<OtherServiceImpl.PackageNode>> getPackageTree(String modulePath){
        return otherService.getPackageTree(modulePath);
    }
}
