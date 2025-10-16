package top.mf.generator.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import org.apache.logging.log4j.util.Strings;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import top.mf.generator.domain.CustomGenCodeBo;
import top.mf.generator.domain.GenTable;
import top.mf.generator.domain.GenTableColumn;
import top.mf.generator.domain.GenTemplate;
import top.mf.generator.domain.bo.GenCodeBo;
import top.mf.generator.domain.bo.GenTemplateBo;
import top.mf.generator.domain.vo.GenTemplateVo;
import top.mf.generator.mapper.GenTableMapper;
import top.mf.generator.mapper.GenTemplateMapper;
import top.mf.generator.service.IGenTemplateService;
import top.mf.generator.util.VelocityInitializer;
import top.mf.generator.util.VelocityUtils;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.File;
import java.io.StringWriter;
import java.sql.Connection;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CodeGenService {
    private final GenTableMapper genTableMapper;
    private final IdentifierGenerator identifierGenerator;
    private final IGenTemplateService genTemplateService;
    private final GenTemplateMapper genTemplateMapper;
    private final DataSource dataSource;

    /**
     * 生成一个模版的代码
     * @param genCodeBo
     */

    @SneakyThrows
    public void genCode(GenCodeBo genCodeBo){

        Long tableId = genCodeBo.getTableId();
        Long templateId = genCodeBo.getTemplateId();
//        HashSet<Long> existTableIds = new HashSet<>(ListUtil.of(1970827185876549634L, 1971490689352658946L, 1971500236561641473L, 1972171889289453569L));
        String modulePath = genCodeBo.getModulePath();
        String frontendPath=genCodeBo.getFrontEndPath();

        Map<Long, String> dataMap = new LinkedHashMap<>();
        // 查询表信息
        GenTable table = genTableMapper.selectGenTableById(tableId);
        List<Long> menuIds = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            menuIds.add(identifierGenerator.nextId(null).longValue());
        }
        table.setMenuIds(menuIds);
        // 设置主键列信息
        setPkColumn(table);
        VelocityContext context = VelocityUtils.prepareContext(table);
        GenTemplate genTemplate = genTemplateMapper.selectById(templateId);
        String path = VelocityUtils.getPath(table, genTemplate, modulePath, frontendPath);
        String codeStr;

        if ("实体类".equals(genTemplate.getSecondType())){
            codeStr = VelocityUtils.genCodeToUpdate(genTemplate, context, table, path);
        }else {
            codeStr = VelocityUtils.genCodeSimple(genTemplate, context);
        }
        if ("数据库".equals(genTemplate.getDataType())&&genCodeBo.isHasSqlExecute()){
            Connection connection = dataSource.getConnection();
            List<String> strings = VelocityUtils.splitSqlStatements(codeStr);
            for (String s : strings) {
                connection.createStatement().execute(s);
            }
            return;
        }
        // 生成代码
        FileUtil.writeUtf8String(codeStr, new File( path));
    }



    public void test1() {
        Long tableId = 1963059393458778113L;
        Boolean hasEntityUpdate = true;
        HashSet<Long> existTableIds = new HashSet<>(ListUtil.of(1970827185876549634L, 1971490689352658946L, 1971500236561641473L, 1972171889289453569L));
        String modulePath = "D:\\code\\testCode\\ruoyi-plus-java";
        String frontendPath="D:\\code\\testCode\\ruoyi-plus-java\\frontendPath";

        Map<Long, String> dataMap = new LinkedHashMap<>();
        // 查询表信息
        GenTable table = genTableMapper.selectGenTableById(tableId);
        List<Long> menuIds = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            menuIds.add(identifierGenerator.nextId(null).longValue());
        }
        table.setMenuIds(menuIds);
        // 设置主键列信息
        setPkColumn(table);
//        VelocityInitializer.initVelocity();

        VelocityContext context = VelocityUtils.prepareContext(table);
        List<GenTemplate> genTables = genTemplateMapper.selectList();
        List<GenTemplate> existGenTableList = genTables.stream()
//            .filter(d -> existTableIds.contains(d.getId()))
            .collect(Collectors.toList());
        for (GenTemplate template : existGenTableList) {
            String vm = template.getTemplateFile();
            StringWriter sw = new StringWriter();
            Velocity.evaluate(context, sw, "gen_" + template.getId(), vm);
            Long key =template.getId();
            //如果是java实体类
            if ("后端".equals(template.getDataType())) {
                if ("实体类".equals(template.getSecondType())) {
                    EntityHandle(table, template, modulePath, sw, context);
                } else {
                    if ("基于模块".equals(template.getCodePathPreType())) {
                        javaSimpleHandle(table, template, modulePath, sw, context);
                    }
                    if ("基于包".equals(template.getCodePathPreType())) {
                        javaSimpleHandle(table, template, modulePath, sw, context);

                    }
                }
            }
            if ("前端".equals(template.getDataType())) {
            frontendHandel(table, template, frontendPath, sw, context);
            }
            if ("数据库".equals(template.getDataType())){
                sqlHandle(table, template, modulePath, sw, context);
            }
            dataMap.put(key, sw.toString());
        }
    }

//    private List<GenTemplateDto> getGenTemplateList() {
//
//
//    }


    /**
     * 生成代码
     * @param template
     * @param context
     * @return
     */
    private String genCodeSimple(GenTemplate template,VelocityContext context){
        String vm = template.getTemplateFile();
        StringWriter sw = new StringWriter();
        Velocity.evaluate(context, sw, "gen_" + template.getId(), vm);
        return sw.toString();
    }


    private void sqlHandle(GenTable table, GenTemplate template, String backupPath, StringWriter sw, VelocityContext context){
        System.out.println(sw.toString());
    }

    private void frontendHandel(GenTable table, GenTemplate template, String codePathPre, StringWriter sw, VelocityContext context){
        List<String> packagePathList = table.getPackagePath();
//        packagePathList.remove(0);
        packagePathList.remove("java");
        String packagePath = Strings.join(packagePathList, '\\');
        Map<String, Object> stringObjectMap = BeanUtil.beanToMap(table);
        String format = StrUtil.format(template.getCodePath(), stringObjectMap);
        String path = "";
        if ("基于包".equals(template.getCodePathPreType())) {
            path = codePathPre + "\\" + "src\\main\\java" + "\\" + packagePath + "\\" + format;
        } else if ("基于模块".equals(template.getCodePathPreType())) {
            path = codePathPre + "\\" + format;
        }
        File file = new File(path);
        if (file.exists()) {
            FileUtil.writeUtf8String(sw.toString(), file);

        } else {
            FileUtil.writeUtf8String(sw.toString(), file);
        }
    }

    private void javaSimpleHandle(GenTable table, GenTemplate template, String backupPath, StringWriter sw, VelocityContext context) {
        List<String> packagePathList = table.getPackagePath();
//        packagePathList.remove(0);
        packagePathList.remove("java");
        String packagePath = Strings.join(packagePathList, '\\');
        Map<String, Object> stringObjectMap = BeanUtil.beanToMap(table);
        String format = StrUtil.format(template.getCodePath(), stringObjectMap);
        String path = "";
        if ("基于包".equals(template.getCodePathPreType())) {
            path = backupPath + "\\" + "src\\main\\java" + "\\" + packagePath + "\\" + format;
        } else if ("基于模块".equals(template.getCodePathPreType())) {
            path = backupPath + "\\" + format;
        }
        File file = new File(path);
        if (file.exists()) {
            FileUtil.writeUtf8String(sw.toString(), file);

        } else {
            FileUtil.writeUtf8String(sw.toString(), file);
        }
    }

    /**
     * 后端实体类的生成逻辑
     *
     * @param table
     * @param template
     * @param backupPath
     * @param sw
     * @param context
     */
    private void EntityHandle(GenTable table, GenTemplate template, String backupPath, StringWriter sw, VelocityContext context) {
        List<String> packagePathList = table.getPackagePath();
//        packagePathList.remove(0);
        packagePathList.remove("java");
        String packagePath = Strings.join(packagePathList, '\\');
        Map<String, Object> stringObjectMap = BeanUtil.beanToMap(table);
        String format = StrUtil.format(template.getCodePath(), stringObjectMap);
        String path = backupPath + "\\" + "src\\main\\java" + "\\" + packagePath + "\\" + format;
        File file = new File(path);
        if (file.exists()) {
            // 读取原文件内容
            String originalContent =  FileUtil.readString(path, java.nio.charset.StandardCharsets.UTF_8);

            List<String> originalLines = Arrays.asList(originalContent.split("\n"));
            // 获取原文件中的所有属性名
            Set<String> originalFields = extractJavaFields(originalLines);
            originalFields.add("createDept");
            originalFields.add("createBy");
            originalFields.add("createTime");
            originalFields.add("updateBy");
            originalFields.add("updateTime");
            originalFields.add("tenantId");
            List<GenTableColumn> GenTableColumnList = table.getColumns();

            Set<String> currentFields = GenTableColumnList.stream().map(d -> d.getJavaField()).collect(Collectors.toSet());
            // 对比属性名，找出新增的属性
            Set<String> newFields = new HashSet<>(currentFields);
            newFields.removeAll(originalFields);
            if (!newFields.isEmpty()) {
                // 找到最后一个属性所在的行号
                int lastFieldLineIndex = findLastFieldLineIndex(originalLines);

                // 生成新增属性的代码
                List<String> newFieldLines = generateNewFieldLines(newFields, GenTableColumnList, context, template);

                // 在原文件最后一个属性的行号后添加新增的属性
                List<String> updatedLines = new ArrayList<>(originalLines);
                updatedLines.addAll(lastFieldLineIndex + 1, newFieldLines);

                // 覆盖原文件
                String updatedContent = String.join("\n", updatedLines);
                FileUtil.writeUtf8String(updatedContent,path);
            } else {
                // todo 没有新增属性，直接覆盖。如果没有新增字段，但java中新增的属性，不能被覆盖。后期采用对每个属性进行对比的方式，替换相关属性
//                                    FileUtils.writeUtf8String(sw.toString(), path);
            }
        } else {
            FileUtil.writeUtf8String(sw.toString(), file);
        }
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


    public void generateCode(CustomGenCodeBo customGenCodeBo) {
        Long tableId = 1963059393458778113L;
        Map<String, String> dataMap = new LinkedHashMap<>();
        // 查询表信息
        GenTable table = genTableMapper.selectGenTableById(tableId);
        List<Long> menuIds = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            menuIds.add(identifierGenerator.nextId(null).longValue());
        }
        table.setMenuIds(menuIds);
        // 设置主键列信息
        setPkColumn(table);
        VelocityInitializer.initVelocity();

        VelocityContext context = VelocityUtils.prepareContext(table);

        // 从数据库获取模板列表并渲染
        GenTemplateBo templateBo = new GenTemplateBo();
        List<GenTemplateVo> templates = genTemplateService.queryList(templateBo);
        for (GenTemplateVo template : templates) {
            String vm = template.getTemplateFile();
            StringWriter sw = new StringWriter();
            Velocity.evaluate(context, sw, "gen_" + template.getId(), vm);
            String key = ObjectUtil.isNotEmpty(template.getOriginFileName()) ? template.getOriginFileName() : ("tpl_" + template.getId());
            dataMap.put(key, sw.toString());
        }
        System.out.println(dataMap);
//        return dataMap;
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
    private List<String> generateNewFieldLines(Set<String> newFields, List<GenTableColumn> allColumns, VelocityContext context, GenTemplate template) {
        List<String> newFieldLines = new ArrayList<>();

        for (String fieldName : newFields) {
            // 根据属性名找到对应的列信息
            GenTableColumn column = allColumns.stream()
                .filter(col -> fieldName.equals(col.getJavaField()))
                .findFirst()
                .orElse(null);
            VelocityContext velocityContext = new VelocityContext();
            velocityContext.put("column", column);
            StringWriter sw = new StringWriter();
            Velocity.evaluate(velocityContext, sw, "gen_", template.getEntityFieldTemplate());
            newFieldLines.add(sw.toString());
//            if (column != null) {
//                // 添加注释
//                if (StringUtils.isNotBlank(column.getColumnComment())) {
//                    newFieldLines.add("    /**");
//                    newFieldLines.add("     * " + column.getColumnComment());
//                    newFieldLines.add("     */");
//                }
//
//                // 添加属性声明
//                String javaType = StringUtils.isNotBlank(column.getJavaType()) ? column.getJavaType() : "String";
//                newFieldLines.add("    private " + javaType + " " + fieldName + ";");
//                newFieldLines.add(""); // 空行分隔
//            }
        }

        return newFieldLines;
    }

}
