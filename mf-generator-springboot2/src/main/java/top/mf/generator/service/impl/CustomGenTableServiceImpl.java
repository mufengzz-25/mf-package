package top.mf.generator.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.velocity.Template;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;

import top.mf.generator.domain.CustomGenCodeBo;
import top.mf.generator.domain.GenTable;
import top.mf.generator.domain.GenTableColumn;
import top.mf.generator.mapper.GenTableColumnMapper;
import top.mf.generator.mapper.GenTableMapper;
import top.mf.generator.util.VelocityInitializer;
import top.mf.generator.util.VelocityUtils;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomGenTableServiceImpl {
    private final GenTableMapper baseMapper;
    private final GenTableColumnMapper genTableColumnMapper;
    /**
     * 项目空间路径
     */
    private static final String PROJECT_PATH = "main\\java";

    /**
     * mybatis空间路径
     */
    private static final String MYBATIS_PATH = "main\\resources\\mapper";

    public void insertCode(CustomGenCodeBo customGenCodeBo) {
        // 查询表信息
        GenTable table = baseMapper.selectGenTableById(customGenCodeBo.getTableId());
        // 设置主键列信息
        setPkColumn(table);
        VelocityInitializer.initVelocity();
        VelocityContext context = VelocityUtils.prepareContext(table);
        // 获取模板列表
        List<String> templates = VelocityUtils.getTemplateList(table.getTplCategory());
        for (String template : templates) {
            // 渲染模板
            StringWriter sw = new StringWriter();
            Template tpl = Velocity.getTemplate(template, StandardCharsets.UTF_8.toString());
            tpl.merge(context, sw);
            String path = getGenPath(table, template, customGenCodeBo);
            // 查询path路径下的文件
            File file = new File(path);
        }
    }

    public HashMap<String, List<String>>  getExistsOrInset(CustomGenCodeBo customGenCodeBo){
        // 读取resources目录下的VM目录
        // 查询表信息
        GenTable table = baseMapper.selectGenTableById(customGenCodeBo.getTableId());
        // 设置主键列信息
        setPkColumn(table);
        VelocityInitializer.initVelocity();
        VelocityContext context = VelocityUtils.prepareContext(table);

        // 获取模板列表
        List<String> errorTemplates = new ArrayList<>();
        List<String> existTemplates = new ArrayList<>();
        List<String> notExistTemplates = new ArrayList<>();

        for (String template : customGenCodeBo.getTemplateList()) {
            // 渲染模板
            StringWriter sw = new StringWriter();
            Template tpl = Velocity.getTemplate(template, StandardCharsets.UTF_8.toString());
            tpl.merge(context, sw);
            if (template.contains("sql.vm")) {
                //如何是sql则不需要生产文件
                if (customGenCodeBo.isHasSqlExecute()) {
                    //执行sql
                }
                continue;
            }
            String path = getGenPath(table, template, customGenCodeBo);
            // 查询path路径下的文件
            File file = new File(path);
            if (file.exists()){
                existTemplates.add(template);
            }else {
                notExistTemplates.add(template);

            }

        }
        HashMap<String, List<String>> map = new HashMap<>();
        if (existTemplates.size() > 0){
            map.put("existTemplates", existTemplates);
            map.put("notExistTemplates", notExistTemplates);
            return map;
        }
        for (String template : customGenCodeBo.getTemplateList()) {
            // 渲染模板
            StringWriter sw = new StringWriter();
            Template tpl = Velocity.getTemplate(template, StandardCharsets.UTF_8.toString());
            tpl.merge(context, sw);
            if (template.contains("sql.vm")) {
                //如何是sql则不需要生产文件
                if (customGenCodeBo.isHasSqlExecute()) {
                    //执行sql
                }
                continue;
            }
            String path = getGenPath(table, template, customGenCodeBo);
            // 查询path路径下的文件
            File file = new File(path);
            FileUtil.writeUtf8String(sw.toString(),path);

        }
        return map;
    }

    /**
     * @param customGenCodeBo
     */
    public void customGenCode(CustomGenCodeBo customGenCodeBo) {
        // 读取resources目录下的VM目录
        // 查询表信息
        GenTable table = baseMapper.selectGenTableById(customGenCodeBo.getTableId());
        // 设置主键列信息
        setPkColumn(table);
        VelocityInitializer.initVelocity();
        VelocityContext context = VelocityUtils.prepareContext(table);

        // 获取模板列表
        List<String> errorTemplates = new ArrayList<>();

        for (String template : customGenCodeBo.getTemplateList()) {
            // 渲染模板
            StringWriter sw = new StringWriter();
            Template tpl = Velocity.getTemplate(template, StandardCharsets.UTF_8.toString());
            tpl.merge(context, sw);
            if (template.contains("sql.vm")) {
                //如何是sql则不需要生产文件
                if (customGenCodeBo.isHasSqlExecute()) {
                    //执行sql
                }
                continue;
            }
            String path = getGenPath(table, template, customGenCodeBo);
            // 查询path路径下的文件
            File file = new File(path);
            if (!file.exists()) {
                // 如果文件不存在，则将模板写入path路径下
//                        FileUtils.writeUtf8String(sw.toString(), path);
            } else {
                // 如果文件存在，判断两个文件是不是java文件
                long count = ListUtil.of("bo.java.vm", "domain.java.vm", "vo.java.vm").stream().filter(d -> StrUtil.contains(template, d)).count();
                //如何是


                if (count > 0) {
                    // 如果是java文件，对比Java文件中的属性是否一致，如果不一致，则将模板文件中新增加的属性添加到原文件中
                    try {
                        // 读取原文件内容
                        String originalContent = FileUtil.readUtf8String(path);
                        List<String> originalLines = Arrays.asList(originalContent.split("\n"));

                        // 获取原文件中的所有属性名
                        Set<String> originalFields = extractJavaFields(originalLines);

                        // 通过tableId查询该表所有的属性名
                        List<GenTableColumn> currentColumns = selectGenTableColumnListByTableId(customGenCodeBo.getTableId());
                        Set<String> currentFields = currentColumns.stream()
                            .map(GenTableColumn::getJavaField)
                            .collect(Collectors.toSet());

                        // 对比属性名，找出新增的属性
                        Set<String> newFields = new HashSet<>(currentFields);
                        newFields.removeAll(originalFields);

                        if (!newFields.isEmpty()) {
                            // 找到最后一个属性所在的行号
                            int lastFieldLineIndex = findLastFieldLineIndex(originalLines);

                            // 生成新增属性的代码
                            List<String> newFieldLines = generateNewFieldLines(newFields, currentColumns);

                            // 在原文件最后一个属性的行号后添加新增的属性
                            List<String> updatedLines = new ArrayList<>(originalLines);
                            updatedLines.addAll(lastFieldLineIndex + 1, newFieldLines);

                            // 覆盖原文件
                            String updatedContent = String.join("\n", updatedLines);
//                                    FileUtils.writeUtf8String(updatedContent, path);
                        } else {
                            // 没有新增属性，直接覆盖
//                                    FileUtils.writeUtf8String(sw.toString(), path);
                        }
                    } catch (Exception e) {
                        log.warn("增量更新Java文件失败，将直接覆盖文件: {}", path, e);
//                                FileUtils.writeUtf8String(sw.toString(), path);
                    }


                } else {
                    // 非Java文件直接覆盖
//                                FileUtils.writeUtf8String(sw.toString(), path);
                }
            }

        }


    }


    /**
     * 设置主键列信息
     *
     * @param table 业务表信息
     */
    public void setPkColumn(GenTable table) {
        for (GenTableColumn column : table.getColumns()) {
            if (column.isPk()) {
                table.setPkColumn(column);
                break;
            }
        }
        if (ObjectUtil.isNull(table.getPkColumn())) {
            table.setPkColumn(table.getColumns().get(0));
        }

    }

    /**
     * 获取代码生成地址
     *
     * @param table    业务表信息
     * @param template 模板文件路径
     * @return 生成地址
     */
    public static String getGenPath(GenTable table, String template, CustomGenCodeBo customGenCodeBo) {
        return getFileName(template, table, customGenCodeBo);
//        String genPath = table.getGenPath();
//        if (StrUtil.equals(genPath, "/")) {
//            return System.getProperty("user.dir") + File.separator + "src" + File.separator + getFileName(template, table,customGenCodeBo);
//        }
//        return genPath + File.separator + getFileName(template, table,customGenCodeBo);
    }
//    public static String getPath(GenTable table, String template,CustomGenCodeBo customGenCodeBo){
//
//    }

    /**
     * 获取文件名
     */
    public static String getFileName(String template, GenTable genTable, CustomGenCodeBo customGenCodeBo) {
        // 文件名称
        String fileName = "";
        // 包路径
        String packageName = genTable.getPackageName();
        // 模块名
        String moduleName = genTable.getModuleName();
        // 大写类名
        String className = genTable.getClassName();
        // 业务名称
        String businessName = genTable.getBusinessName();

        String javaPath = customGenCodeBo.getPackagePath();
        String mybatisPath = customGenCodeBo.getModulePath() + "\\src\\" + MYBATIS_PATH + "\\" + moduleName;
        String vuePath = customGenCodeBo.getFrontEndPath() + "\\src";


        if (template.contains("domain.java.vm")) {
            fileName = StrUtil.format("{}/domain/{}.java", javaPath, className);
        }
        if (template.contains("vo.java.vm")) {
            fileName = StrUtil.format("{}/domain/vo/{}Vo.java", javaPath, className);
        }
        if (template.contains("bo.java.vm")) {
            fileName = StrUtil.format("{}/domain/bo/{}Bo.java", javaPath, className);
        }
        if (template.contains("mapper.java.vm")) {
            fileName = StrUtil.format("{}/mapper/{}Mapper.java", javaPath, className);
        } else if (template.contains("service.java.vm")) {
            fileName = StrUtil.format("{}/service/I{}Service.java", javaPath, className);
        } else if (template.contains("serviceImpl.java.vm")) {
            fileName = StrUtil.format("{}/service/impl/{}ServiceImpl.java", javaPath, className);
        } else if (template.contains("controller.java.vm")) {
            fileName = StrUtil.format("{}/controller/{}Controller.java", javaPath, className);
        } else if (template.contains("mapper.xml.vm")) {
            fileName = StrUtil.format("{}/{}Mapper.xml", mybatisPath, className);
        } else if (template.contains("sql.vm")) {
            fileName = businessName + "Menu.sql";
        } else if (template.contains("api.ts.vm")) {
            fileName = StrUtil.format("{}/api/{}/{}/index.ts", vuePath, moduleName, businessName);
        } else if (template.contains("types.ts.vm")) {
            fileName = StrUtil.format("{}/api/{}/{}/types.ts", vuePath, moduleName, businessName);
        } else if (template.contains("index.vue.vm")) {
            fileName = StrUtil.format("{}/views/{}/{}/index.vue", vuePath, moduleName, businessName);
        } else if (template.contains("index-tree.vue.vm")) {
            fileName = StrUtil.format("{}/views/{}/{}/index.vue", vuePath, moduleName, businessName);
        }
        return fileName;
    }

    /**
     * 从Java文件行中提取属性名
     *
     * @param lines Java文件行列表
     * @return 属性名集合
     */
    private Set<String> extractJavaFields(List<String> lines) {
        Set<String> fields = new HashSet<>();
        // 匹配Java属性声明的正则表达式
        Pattern fieldPattern = Pattern.compile("\\s*private\\s+\\w+\\s+(\\w+)\\s*[;=]");

        for (String line : lines) {
            Matcher matcher = fieldPattern.matcher(line.trim());
            if (matcher.find()) {
                fields.add(matcher.group(1));
            }
        }
        return fields;
    }

    /**
     * 查询业务字段列表
     *
     * @param tableId 业务字段编号
     * @return 业务字段集合
     */
    public List<GenTableColumn> selectGenTableColumnListByTableId(Long tableId) {
        return genTableColumnMapper.selectList(new LambdaQueryWrapper<GenTableColumn>()
            .eq(GenTableColumn::getTableId, tableId)
            .orderByAsc(GenTableColumn::getSort));
    }

    /**
     * 找到最后一个属性所在的行号
     *
     * @param lines Java文件行列表
     * @return 最后一个属性的行号，如果没找到返回-1
     */
    private int findLastFieldLineIndex(List<String> lines) {
        Pattern fieldPattern = Pattern.compile("\\s*private\\s+\\w+\\s+\\w+\\s*[;=]");
        int lastFieldIndex = -1;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (fieldPattern.matcher(line).find()) {
                lastFieldIndex = i;
            }
        }
        return lastFieldIndex;
    }

    /**
     * 生成新增属性的代码行
     *
     * @param newFields  新增属性名集合
     * @param allColumns 所有列信息
     * @return 新增属性的代码行列表
     */
    private List<String> generateNewFieldLines(Set<String> newFields, List<GenTableColumn> allColumns) {
        List<String> newFieldLines = new ArrayList<>();

        for (String fieldName : newFields) {
            // 根据属性名找到对应的列信息
            GenTableColumn column = allColumns.stream()
                .filter(col -> fieldName.equals(col.getJavaField()))
                .findFirst()
                .orElse(null);

            if (column != null) {
                // 添加注释
                if (StrUtil.isNotBlank(column.getColumnComment())) {
                    newFieldLines.add("    /**");
                    newFieldLines.add("     * " + column.getColumnComment());
                    newFieldLines.add("     */");
                }

                // 添加属性声明
                String javaType = StrUtil.isNotBlank(column.getJavaType()) ? column.getJavaType() : "String";
                newFieldLines.add("    private " + javaType + " " + fieldName + ";");
                newFieldLines.add(""); // 空行分隔
            }
        }

        return newFieldLines;
    }
}
