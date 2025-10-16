package top.mf.generator.util;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import org.apache.velocity.app.Velocity;

import top.mf.generator.constant.GenConstants;

import top.mf.generator.domain.GenTable;
import top.mf.generator.domain.GenTableColumn;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.velocity.VelocityContext;
import top.mf.generator.domain.GenTemplate;
import top.mf.generator.helper.DataBaseHelper;

import java.io.File;
import java.io.StringWriter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 模板处理工具类
 *
 * @author ruoyi
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class VelocityUtils {

    /**
     * 项目空间路径
     */
    private static final String PROJECT_PATH = "main/java";

    /**
     * mybatis空间路径
     */
    private static final String MYBATIS_PATH = "main/resources/mapper";

    /**
     * 默认上级菜单，系统工具
     */
    private static final String DEFAULT_PARENT_MENU_ID = "3";

    /**
     * 设置模板变量信息
     *
     * @return 模板列表
     */
    public static VelocityContext prepareContext(GenTable genTable) {
        String moduleName = genTable.getModuleName();
        String businessName = genTable.getBusinessName();
        String packageName = genTable.getPackageName();
        String tplCategory = genTable.getTplCategory();
        String functionName = genTable.getFunctionName();

        VelocityContext velocityContext = new VelocityContext();
        velocityContext.put("tplCategory", genTable.getTplCategory());
        velocityContext.put("tableName", genTable.getTableName());
        velocityContext.put("functionName", StringUtils.isNotEmpty(functionName) ? functionName : "【请填写功能名称】");
        velocityContext.put("ClassName", genTable.getClassName());
        velocityContext.put("className", StringUtils.uncapitalize(genTable.getClassName()));
        velocityContext.put("moduleName", genTable.getModuleName());
        velocityContext.put("BusinessName", StringUtils.capitalize(genTable.getBusinessName()));
        velocityContext.put("businessName", genTable.getBusinessName());
        velocityContext.put("basePackage", getPackagePrefix(packageName));
        velocityContext.put("packageName", packageName);
        velocityContext.put("author", genTable.getFunctionAuthor());
        velocityContext.put("datetime", new Date());
        velocityContext.put("pkColumn", genTable.getPkColumn());
        velocityContext.put("importList", getImportList(genTable));
        velocityContext.put("permissionPrefix", getPermissionPrefix(moduleName, businessName));
        velocityContext.put("columns", genTable.getColumns());
        velocityContext.put("table", genTable);
        velocityContext.put("dicts", getDicts(genTable));
        setMenuVelocityContext(velocityContext, genTable);
        if (GenConstants.TPL_TREE.equals(tplCategory)) {
            setTreeVelocityContext(velocityContext, genTable);
        }
        return velocityContext;
    }

    public static void setMenuVelocityContext(VelocityContext context, GenTable genTable) {
        String options = genTable.getOptions();
        Dict paramsObj = JSONUtil.toBean(options, Dict.class);

        String parentMenuId = getParentMenuId(paramsObj);
        context.put("parentMenuId", parentMenuId);
    }

    public static void setTreeVelocityContext(VelocityContext context, GenTable genTable) {
        String options = genTable.getOptions();
        Dict paramsObj = JSONUtil.toBean(options, Dict.class);
        String treeCode = getTreecode(paramsObj);
        String treeParentCode = getTreeParentCode(paramsObj);
        String treeName = getTreeName(paramsObj);

        context.put("treeCode", treeCode);
        context.put("treeParentCode", treeParentCode);
        context.put("treeName", treeName);
        context.put("expandColumn", getExpandColumn(genTable));
        if (paramsObj.containsKey(GenConstants.TREE_PARENT_CODE)) {
            context.put("tree_parent_code", paramsObj.get(GenConstants.TREE_PARENT_CODE));
        }
        if (paramsObj.containsKey(GenConstants.TREE_NAME)) {
            context.put("tree_name", paramsObj.get(GenConstants.TREE_NAME));
        }
    }

    /**
     * 获取模板信息
     *
     * @return 模板列表
     */
    public static List<String> getTemplateList(String tplCategory) {
        List<String> templates = new ArrayList<>();
        templates.add("vm/java/domain.java.vm");
        templates.add("vm/java/vo.java.vm");
        templates.add("vm/java/bo.java.vm");
        templates.add("vm/java/mapper.java.vm");
        templates.add("vm/java/service.java.vm");
        templates.add("vm/java/serviceImpl.java.vm");
        templates.add("vm/java/controller.java.vm");
        templates.add("vm/xml/mapper.xml.vm");
        if (DataBaseHelper.isOracle()) {
            templates.add("vm/sql/oracle/sql.vm");
        } else if (DataBaseHelper.isPostgerSql()) {
            templates.add("vm/sql/postgres/sql.vm");
        } else if (DataBaseHelper.isSqlServer()) {
            templates.add("vm/sql/sqlserver/sql.vm");
        } else {
            templates.add("vm/sql/sql.vm");
        }
        templates.add("vm/ts/api.ts.vm");
        templates.add("vm/ts/types.ts.vm");
        if (GenConstants.TPL_CRUD.equals(tplCategory)) {
            templates.add("vm/vue/index.vue.vm");
        } else if (GenConstants.TPL_TREE.equals(tplCategory)) {
            templates.add("vm/vue/index-tree.vue.vm");
        }
        return templates;
    }

    /**
     * 获取文件名
     */
    public static String getFileName(String template, GenTable genTable) {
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

        String javaPath = PROJECT_PATH + "/" + StringUtils.replace(packageName, ".", "/");
        String mybatisPath = MYBATIS_PATH + "/" + moduleName;
        String vuePath = "vue";

        if (template.contains("domain.java.vm")) {
            fileName = StringUtils.format("{}/domain/{}.java", javaPath, className);
        }
        if (template.contains("vo.java.vm")) {
            fileName = StringUtils.format("{}/domain/vo/{}Vo.java", javaPath, className);
        }
        if (template.contains("bo.java.vm")) {
            fileName = StringUtils.format("{}/domain/bo/{}Bo.java", javaPath, className);
        }
        if (template.contains("mapper.java.vm")) {
            fileName = StringUtils.format("{}/mapper/{}Mapper.java", javaPath, className);
        } else if (template.contains("service.java.vm")) {
            fileName = StringUtils.format("{}/service/I{}Service.java", javaPath, className);
        } else if (template.contains("serviceImpl.java.vm")) {
            fileName = StringUtils.format("{}/service/impl/{}ServiceImpl.java", javaPath, className);
        } else if (template.contains("controller.java.vm")) {
            fileName = StringUtils.format("{}/controller/{}Controller.java", javaPath, className);
        } else if (template.contains("mapper.xml.vm")) {
            fileName = StringUtils.format("{}/{}Mapper.xml", mybatisPath, className);
        } else if (template.contains("sql.vm")) {
            fileName = businessName + "Menu.sql";
        } else if (template.contains("api.ts.vm")) {
            fileName = StringUtils.format("{}/api/{}/{}/index.ts", vuePath, moduleName, businessName);
        } else if (template.contains("types.ts.vm")) {
            fileName = StringUtils.format("{}/api/{}/{}/types.ts", vuePath, moduleName, businessName);
        } else if (template.contains("index.vue.vm")) {
            fileName = StringUtils.format("{}/views/{}/{}/index.vue", vuePath, moduleName, businessName);
        } else if (template.contains("index-tree.vue.vm")) {
            fileName = StringUtils.format("{}/views/{}/{}/index.vue", vuePath, moduleName, businessName);
        }
        return fileName;
    }

    /**
     * 获取包前缀
     *
     * @param packageName 包名称
     * @return 包前缀名称
     */
    public static String getPackagePrefix(String packageName) {
        int lastIndex = packageName.lastIndexOf(".");
        return StringUtils.substring(packageName, 0, lastIndex);
    }

    /**
     * 根据列类型获取导入包
     *
     * @param genTable 业务表对象
     * @return 返回需要导入的包列表
     */
    public static HashSet<String> getImportList(GenTable genTable) {
        List<GenTableColumn> columns = genTable.getColumns();
        HashSet<String> importList = new HashSet<>();
        for (GenTableColumn column : columns) {
            if (!column.isSuperColumn() && GenConstants.TYPE_DATE.equals(column.getJavaType())) {
                importList.add("java.util.Date");
                importList.add("com.fasterxml.jackson.annotation.JsonFormat");
            } else if (!column.isSuperColumn() && GenConstants.TYPE_BIGDECIMAL.equals(column.getJavaType())) {
                importList.add("java.math.BigDecimal");
            } else if (!column.isSuperColumn() && "imageUpload".equals(column.getHtmlType())) {
                importList.add("org.dromara.common.translation.annotation.Translation");
                importList.add("org.dromara.common.translation.constant.TransConstant");
            }
        }
        return importList;
    }

    /**
     * 根据列类型获取字典组
     *
     * @param genTable 业务表对象
     * @return 返回字典组
     */
    public static String getDicts(GenTable genTable) {
        List<GenTableColumn> columns = genTable.getColumns();
        Set<String> dicts = new HashSet<>();
        addDicts(dicts, columns);
        return StringUtils.join(dicts, ", ");
    }

    /**
     * 添加字典列表
     *
     * @param dicts   字典列表
     * @param columns 列集合
     */
    public static void addDicts(Set<String> dicts, List<GenTableColumn> columns) {
        for (GenTableColumn column : columns) {
            if (!column.isSuperColumn() && StringUtils.isNotEmpty(column.getDictType()) && StringUtils.equalsAny(
                column.getHtmlType(),
                new String[]{GenConstants.HTML_SELECT, GenConstants.HTML_RADIO, GenConstants.HTML_CHECKBOX})) {
                dicts.add("'" + column.getDictType() + "'");
            }
        }
    }

    /**
     * 获取权限前缀
     *
     * @param moduleName   模块名称
     * @param businessName 业务名称
     * @return 返回权限前缀
     */
    public static String getPermissionPrefix(String moduleName, String businessName) {
        return StringUtils.format("{}:{}", moduleName, businessName);
    }

    /**
     * 获取上级菜单ID字段
     *
     * @param paramsObj 生成其他选项
     * @return 上级菜单ID字段
     */
    public static String getParentMenuId(Dict paramsObj) {
        if (CollUtil.isNotEmpty(paramsObj) && paramsObj.containsKey(GenConstants.PARENT_MENU_ID)
            && StringUtils.isNotEmpty(paramsObj.getStr(GenConstants.PARENT_MENU_ID))) {
            return paramsObj.getStr(GenConstants.PARENT_MENU_ID);
        }
        return DEFAULT_PARENT_MENU_ID;
    }

    /**
     * 获取树编码
     *
     * @param paramsObj 生成其他选项
     * @return 树编码
     */
    public static String getTreecode(Map<String, Object> paramsObj) {
        if (CollUtil.isNotEmpty(paramsObj) && paramsObj.containsKey(GenConstants.TREE_CODE)) {
            return StringUtils.toCamelCase(Convert.toStr(paramsObj.get(GenConstants.TREE_CODE)));
        }
        return StringUtils.EMPTY;
    }

    /**
     * 获取树父编码
     *
     * @param paramsObj 生成其他选项
     * @return 树父编码
     */
    public static String getTreeParentCode(Dict paramsObj) {
        if (CollUtil.isNotEmpty(paramsObj) && paramsObj.containsKey(GenConstants.TREE_PARENT_CODE)) {
            return StringUtils.toCamelCase(paramsObj.getStr(GenConstants.TREE_PARENT_CODE));
        }
        return StringUtils.EMPTY;
    }

    /**
     * 获取树名称
     *
     * @param paramsObj 生成其他选项
     * @return 树名称
     */
    public static String getTreeName(Dict paramsObj) {
        if (CollUtil.isNotEmpty(paramsObj) && paramsObj.containsKey(GenConstants.TREE_NAME)) {
            return StringUtils.toCamelCase(paramsObj.getStr(GenConstants.TREE_NAME));
        }
        return StringUtils.EMPTY;
    }

    /**
     * 获取需要在哪一列上面显示展开按钮
     *
     * @param genTable 业务表对象
     * @return 展开按钮列序号
     */
    public static int getExpandColumn(GenTable genTable) {
        String options = genTable.getOptions();

        Dict paramsObj = JSONUtil.toBean(options, Dict.class);
        String treeName = paramsObj.getStr(GenConstants.TREE_NAME);
        int num = 0;
        for (GenTableColumn column : genTable.getColumns()) {
            if (column.isList()) {
                num++;
                String columnName = column.getColumnName();
                if (columnName.equals(treeName)) {
                    break;
                }
            }
        }
        return num;
    }

    /**
     * 生成代码
     *
     * @param template
     * @param context
     * @return
     */
    public static String genCodeSimple(GenTemplate template, VelocityContext context) {
        String vm = template.getTemplateFile();
        StringWriter sw = new StringWriter();
        Velocity.evaluate(context, sw, "gen_" + template.getId(), vm);
        return sw.toString();
    }

    /**
     * 更新代码
     *
     * @param template
     * @param context
     * @param table
     * @param codePathPre
     * @return
     */
    public static String genCodeToUpdate(GenTemplate template, VelocityContext context, GenTable table, String path) {
        String vm = template.getTemplateFile();
        StringWriter sw = new StringWriter();
        Velocity.evaluate(context, sw, "gen_" + template.getId(), vm);
        File file = new File(path);
        if (file.exists()) {
            // 读取原文件内容
            String originalContent = FileUtil.readUtf8String(path);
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
                return updatedContent;
            } else {
                return originalContent;
            }
        } else {
            return sw.toString();
        }
    }

    /**
     * 从Java文件行中提取属性名
     *
     * @param lines Java文件行列表
     * @return 属性名集合
     */
    private static Set<String> extractJavaFields(List<String> lines) {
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
     * 找到最后一个属性所在的行号
     *
     * @param lines Java文件行列表
     * @return 最后一个属性的行号，如果没找到返回-1
     */
    public static int findLastFieldLineIndex(List<String> lines) {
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
    public static List<String> generateNewFieldLines(Set<String> newFields, List<GenTableColumn> allColumns, VelocityContext context, GenTemplate template) {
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
        }

        return newFieldLines;
    }

    public static String getPath(GenTable genTable, GenTemplate genTemplate, String modulePath, String frontendPath) {
        HashMap<String, String> strMap = new HashMap<>();
        strMap.put("modulePath", modulePath);
        strMap.put("frontendPath", frontendPath);
        strMap.put("packagePath", String.join("/", genTable.getPackagePath()));
        strMap.put("className", genTable.getClassName());
        strMap.put("moduleName", genTable.getModuleName());
        strMap.put("businessName", genTable.getBusinessName());
        String codePath = genTemplate.getCodePath();
        String format = StrUtil.format(codePath, strMap);
        return format;
    }

    /**
     * 移除SQL字符串中的所有注释，并将多条SQL语句分割成List返回
     * @param sqlContent 包含注释和多条SQL的字符串
     * @return 移除注释并分割后的SQL语句列表
     */
    public static List<String> splitSqlStatements(String sqlContent) {
        if (sqlContent == null) {
            return Collections.emptyList();
        }
        // 1. 移除多行注释 /* ... */
        String noMultiLineComment = sqlContent.replaceAll("/\\*.*?\\*/", " ");
        // 2. 移除单行注释 -- ...（到行尾）
        String noSingleLineComment = noMultiLineComment.replaceAll("(?m)--.*?$", " ");
        // 3. 移除单行注释 # ...（到行尾）
//        String noHashComment = noSingleLineComment.replaceAll("(?m)#.*?$", " ");
        // 4. 按分号分割
        String[] sqlArr = noSingleLineComment.split(";");
        List<String> result = new ArrayList<>();
        for (String sql : sqlArr) {
            String trimmed = sql.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
