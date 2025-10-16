package top.mf.generator.domain;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Maven模块信息
 *
 * @author mufeng
 */
@Data
public class ModuleInfo {

    /**
     * 模块名称 (groupId:artifactId)
     */
    private String name;

    /**
     * 绝对路径
     */
    private String absolutePath;

    /**
     * 父模块名称 (parent的groupId:artifactId，如果没有parent标签，则为null)
     */
    private String parentModuleName;

    /**
     * 子模块名称列表 (module标签列表，如果没有module标签，则为空)
     */
    private List<String> childModuleNames;

    /**
     * 子模块对象列表
     */
    private List<ModuleInfo> childModules=new ArrayList<>();

    /**
     * 是否为根节点
     */
    private boolean isRoot;

    /**
     * 模块层级
     */
    private int level;

    public ModuleInfo() {
        this.childModuleNames = new java.util.ArrayList<>();
        this.childModules = new java.util.ArrayList<>();
        this.isRoot = false;
        this.level = 0;
    }
}
