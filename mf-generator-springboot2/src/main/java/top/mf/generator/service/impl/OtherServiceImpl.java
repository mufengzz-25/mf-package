package top.mf.generator.service.impl;

import top.mf.generator.domain.ModuleInfo;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import top.mf.generator.domain.R;
import top.mf.generator.service.OtherService;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OtherServiceImpl implements OtherService {





    /**
     * 获取模块树状结构
     *
     * @return 模块树状结构
     */
    public R<List<PackageNode>> getPackageTree(@RequestParam String modulePath){
        try {
            if (modulePath == null || modulePath.isEmpty()) {
                return R.ok(new ArrayList<>());
            }
            Path javaDir = Paths.get(modulePath, "src", "main", "java");
            if (!Files.exists(javaDir) || !Files.isDirectory(javaDir)) {
                return R.ok(new ArrayList<>());
            }
            List<PackageNode> collect = Files.list(javaDir).map(d -> {
                try {
                    return buildDirTree(d);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }).collect(Collectors.toList());
//            PackageNode root = buildDirTree(javaDir);
            return R.ok(collect);
        } catch (Exception e) {
            return R.fail("获取包路径树失败: " + e.getMessage());
        }
    }

    private PackageNode buildDirTree(Path dir) throws Exception {
        PackageNode node = new PackageNode();
        node.setName(dir.getFileName() == null ? dir.toString() : dir.getFileName().toString());
        node.setAbsolutePath(dir.toAbsolutePath().toString());
        List<PackageNode> children = new ArrayList<>();
        // 仅遍历子目录
        try (java.util.stream.Stream<Path> stream = Files.list(dir)) {
            stream.filter(Files::isDirectory)
                .sorted()
                .forEach(sub -> {
                    try {
                        children.add(buildDirTree(sub));
                    } catch (Exception ignored) { }
                });
        }
        node.setChildren(children);
        return node;
    }

    public static class PackageNode {
        private String name;
        private String absolutePath;
        private List<PackageNode> children;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getAbsolutePath() { return absolutePath; }
        public void setAbsolutePath(String absolutePath) { this.absolutePath = absolutePath; }
        public List<PackageNode> getChildren() { return children; }
        public void setChildren(List<PackageNode> children) { this.children = children; }
    }

    @Override
    public R<List<ModuleInfo>> getModuleTree() {
        try {
            // 获取项目根路径
            String projectRoot = System.getProperty("user.dir");
            Path rootPath = Paths.get(projectRoot);

            // 递归查找所有pom.xml文件
            List<Path> pomFiles = findPomFiles(rootPath);

            // 解析所有pom.xml文件，创建模块信息对象
            List<ModuleInfo> allModules = new ArrayList<>();
            for (Path pomFile : pomFiles) {
                ModuleInfo moduleInfo = parsePomFile(pomFile);
                if (moduleInfo != null) {
                    allModules.add(moduleInfo);
                }
            }

            // 构建模块树状结构
            ModuleInfo rootModules = buildModuleTree(allModules);
            ArrayList<ModuleInfo> moduleInfos = new ArrayList<>();
            moduleInfos.add(rootModules);
            return R.ok(moduleInfos);
        } catch (Exception e) {
            return R.fail("获取模块树失败: " + e.getMessage());
        }
    }

    /**
     * 递归查找所有pom.xml文件
     *
     * @param rootPath 根路径
     * @return pom.xml文件路径列表
     */
    private List<Path> findPomFiles(Path rootPath) {
        List<Path> pomFiles = new ArrayList<>();
        try {
            Files.walk(rootPath)
                .filter(path -> path.getFileName().toString().equals("pom.xml"))
                .forEach(pomFiles::add);
        } catch (IOException e) {
            throw new RuntimeException("查找pom.xml文件失败", e);
        }
        return pomFiles;
    }

    /**
     * 解析pom.xml文件，创建模块信息对象
     *
     * @param pomFile pom.xml文件路径
     * @return 模块信息对象
     */
    private ModuleInfo parsePomFile(Path pomFile) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(pomFile.toFile());

            Element root = document.getDocumentElement();
            ModuleInfo moduleInfo = new ModuleInfo();

            // 设置绝对路径
            moduleInfo.setAbsolutePath(pomFile.getParent().toAbsolutePath().toString());

            // 1. 获取root标签下的一级标签groupId和artifactId
            String groupId = getDirectChildText(root, "groupId");
            String artifactId = getDirectChildText(root, "artifactId");

            // 2. 如果没有groupId，尝试从parent标签下的一级标签获取
            if (groupId == null || groupId.isEmpty()) {
                Element parent = getDirectChild(root, "parent");
                if (parent != null) {
                    groupId = getDirectChildText(parent, "groupId");
                }
            }

            // 构建模块名称
            if (groupId != null && artifactId != null) {
                moduleInfo.setName(groupId + ":" + artifactId);
            } else if (artifactId != null) {
                moduleInfo.setName(artifactId);
            } else {
                return null; // 无效的pom文件
            }

            // 3. 获取父模块信息 - 从root标签下的一级标签parent标签下的一级标签获取
            Element parent = getDirectChild(root, "parent");
            if (parent != null) {
                String parentGroupId = getDirectChildText(parent, "groupId");
                String parentArtifactId = getDirectChildText(parent, "artifactId");
                if (parentGroupId != null && parentArtifactId != null) {
                    moduleInfo.setParentModuleName(parentGroupId + ":" + parentArtifactId);
                }
            }

            // 获取子模块列表 - 从root标签下的一级标签modules标签下获取
            Element modules = getDirectChild(root, "modules");
            if (modules != null) {
                NodeList moduleNodes = modules.getElementsByTagName("module");
                List<String> childModuleNames = new ArrayList<>();
                for (int i = 0; i < moduleNodes.getLength(); i++) {
                    Element moduleElement = (Element) moduleNodes.item(i);
                    String moduleName = moduleElement.getTextContent().trim();
                    if (!moduleName.isEmpty()) {
                        // 解析子模块的实际 groupId:artifactId
                        String childModuleName = getChildModuleActualName(pomFile.getParent(), moduleName, groupId);
                        if (childModuleName != null) {
                            childModuleNames.add(childModuleName);
                        }
                    }
                }
                moduleInfo.setChildModuleNames(childModuleNames);
            }

            return moduleInfo;
        } catch (Exception e) {
            throw new RuntimeException("解析pom.xml文件失败: " + pomFile, e);
        }
    }

    /**
     * 构建模块树状结构
     *
     * @param allModules 所有模块列表
     * @return 根模块列表
     */
    private ModuleInfo buildModuleTree(List<ModuleInfo> allModules) {
        // 创建模块映射，便于查找
        Map<String, ModuleInfo> moduleMap = allModules.stream()
            .collect(Collectors.toMap(ModuleInfo::getName, module -> module));
        //获取唯一根节点
        String projectRoot = System.getProperty("user.dir");
        Path rootPath = Paths.get(projectRoot+"/pom.xml");
        ModuleInfo moduleInfo = parsePomFile(rootPath);

        buildTree(moduleInfo, moduleMap);
        return moduleInfo;
    }

    private void buildTree(ModuleInfo rootNode, Map<String, ModuleInfo> moduleMap) {
        List<String> childModuleNames = rootNode.getChildModuleNames();
        for (String childModuleName : childModuleNames) {
            ModuleInfo childModule = moduleMap.get(childModuleName);
            if (childModule != null) {
                buildTree(childModule, moduleMap);
                rootNode.getChildModules().add(childModule);
            }
        }

    }


    /**
     * 获取子模块的实际 groupId:artifactId
     *
     * @param parentPath 父模块路径
     * @param moduleName 子模块名称（来自parent的modules标签）
     * @param parentGroupId 父模块的groupId（备用）
     * @return 子模块的实际 groupId:artifactId
     */
    private String getChildModuleActualName(Path parentPath, String moduleName, String parentGroupId) {
        try {
            // 构造子模块的pom.xml路径
            Path childPomPath = parentPath.resolve(moduleName).resolve("pom.xml");

            if (!Files.exists(childPomPath)) {
                // 如果子模块pom.xml不存在，使用父模块groupId + 模块名称
                return (parentGroupId != null ? parentGroupId : "") + ":" + moduleName;
            }

            // 解析子模块的pom.xml文件
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(childPomPath.toFile());
            Element root = document.getDocumentElement();

            // 获取子模块的groupId和artifactId
            String childGroupId = getDirectChildText(root, "groupId");
            String childArtifactId = getDirectChildText(root, "artifactId");

            // 如果子模块没有groupId，从parent标签获取
            if (childGroupId == null || childGroupId.isEmpty()) {
                Element parent = getDirectChild(root, "parent");
                if (parent != null) {
                    childGroupId = getDirectChildText(parent, "groupId");
                }
            }

            // 如果还是没有groupId，使用父模块的groupId
            if (childGroupId == null || childGroupId.isEmpty()) {
                childGroupId = parentGroupId;
            }

            // 构造完整的模块名称
            if (childGroupId != null && childArtifactId != null) {
                return childGroupId + ":" + childArtifactId;
            } else if (childArtifactId != null) {
                return childArtifactId;
            } else {
                // 如果都获取不到，使用模块目录名称
                return (parentGroupId != null ? parentGroupId : "") + ":" + moduleName;
            }

        } catch (Exception e) {
            // 解析失败时，使用默认命名规则
            return (parentGroupId != null ? parentGroupId : "") + ":" + moduleName;
        }
    }

    /**
     * 获取直接子元素的文本内容（只查找一级子元素）
     *
     * @param parent  父元素
     * @param tagName 标签名
     * @return 文本内容
     */
    private String getDirectChildText(Element parent, String tagName) {
        Element element = getDirectChild(parent, tagName);
        return element != null ? element.getTextContent().trim() : null;
    }

    /**
     * 获取直接子元素（只查找一级子元素）
     *
     * @param parent  父元素
     * @param tagName 标签名
     * @return 直接子元素
     */
    private Element getDirectChild(Element parent, String tagName) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            if (children.item(i) instanceof Element) {
                Element child = (Element) children.item(i);
                if (tagName.equals(child.getTagName())) {
                    return child;
                }
            }
        }
        return null;
    }

}
