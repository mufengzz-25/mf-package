package top.mf.ding.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.tree.TreeUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.aliyun.dingtalkyida_1_0.models.GetFieldDefByUuidResponse;
import com.aliyun.dingtalkyida_1_0.models.GetFieldDefByUuidResponseBody;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.google.gson.internal.LinkedTreeMap;
import io.github.mufengzz.yida.service.DingAccessTokenService;
import io.github.mufengzz.yida.service.DingClientService;
import io.github.mufengzz.yida.util.YidaUtil;
import lombok.SneakyThrows;
import org.apache.logging.log4j.util.Strings;
import org.apache.velocity.VelocityContext;
import org.apache.velocity.app.Velocity;
import org.springframework.stereotype.Service;
import top.mf.ding.domain.MfDingColumn;
import top.mf.ding.domain.MfDingTable;
import top.mf.ding.mapper.MfDingColumnMapper;
import top.mf.ding.mapper.MfDingTableMapper;
import top.mf.ding.service.DingTemplateExcelService;
import top.mf.ding.uitl.DingdingUtil;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class DingTemplateExcelServiceImpl implements DingTemplateExcelService {
    @Resource
    MfDingTableMapper mfDingTableMapper;
    @Resource
    MfDingColumnMapper mfDingColumnMapper;
    @Resource
    IdentifierGenerator identifierGenerator;
    @Resource
    DingAccessTokenService dingAccessTokenService;
    @Resource
    DingClientService dingClientService;

    /**
     * s生成java类
     *
     * @param tableId
     */
    public void genJava(Long tableId, HttpServletResponse response) {
        MfDingTable mfDingTable = mfDingTableMapper.selectById(tableId);
        List<MfDingColumn> mfDingColumns = mfDingColumnMapper.selectList(
                new LambdaQueryWrapper<MfDingColumn>()
                        .eq(MfDingColumn::getTableId, tableId)
                        .eq(MfDingColumn::getHasSelect, true)
        );
        Map<Long, MfDingColumn> columnIdMap = mfDingColumns.stream().collect(Collectors.toMap(d -> d.getId(), d -> d));
        Map<Long, List<MfDingColumn>> parentIdMap = mfDingColumns.stream().collect(Collectors.groupingBy(d -> d.getParentId()));
        String accessToken = dingAccessTokenService.getDingAccessToken();
        GetFieldDefByUuidResponseBody formComponentInfo = getFormComponentInfo(accessToken, mfDingTable.getAppType(), mfDingTable.getSystemToken(), mfDingTable.getFormid());
        List<GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult> result = formComponentInfo.getResult();
        ArrayList<GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult> resList = new ArrayList<>();
        for (GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult res : result) {
            resList.add(res);
            if (res.getChildren() != null) {
                List<GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult> list = JSONUtil.toList(res.getChildren(), GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult.class);
                resList.addAll(list);
            }
        }
        Map<String, GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult> resMap = resList.stream().collect(Collectors.toMap(d -> d.getFieldId(), d -> d));

        List<MfDingColumn> mfDingColumns1 = parentIdMap.get(0L);
        VelocityContext context1 = getContext(mfDingColumns1, resMap, mfDingTable.getClassName(), mfDingTable.getTableName());
        parentIdMap.remove(0L);
        ArrayList<VelocityContext> velocityContexts = new ArrayList<>();
        parentIdMap.forEach((parentId, children) -> {
            MfDingColumn mfDingColumn = columnIdMap.get(parentId);
            VelocityContext context = getContext(children, resMap, StrUtil.upperFirst(mfDingColumn.getJavaFieldName()), mfDingColumn.getComponentCh());
            velocityContexts.add(context);
        });
        context1.put("children", velocityContexts);

        String s = FileUtil.readString("classPath:vm/java.vm", "utf-8");
        StringWriter javaStr = new StringWriter();
        Velocity.evaluate(context1, javaStr, "gen_", s);
        String s1 = FileUtil.readString("classPath:vm/sql.vm", "utf-8");
        StringWriter sqlStr = new StringWriter();
        Velocity.evaluate(context1, sqlStr, "gen_", s1);

        // 创建临时文件并写入内容
        try {
            // 设置响应头
            response.setContentType("application/zip");
            response.setHeader("Content-Disposition", "attachment; filename=" + mfDingTable.getClassName() + "_generated.zip");

            // 创建ZIP输出流
            try (ZipOutputStream zipOut = new ZipOutputStream(response.getOutputStream())) {
                // 添加Java文件到ZIP
                ZipEntry javaEntry = new ZipEntry(mfDingTable.getClassName() + ".java");
                zipOut.putNextEntry(javaEntry);
                zipOut.write(javaStr.toString().getBytes(StandardCharsets.UTF_8));
                zipOut.closeEntry();

                // 添加SQL文件到ZIP
                ZipEntry sqlEntry = new ZipEntry(mfDingTable.getClassName() + ".sql");
                zipOut.putNextEntry(sqlEntry);
                zipOut.write(sqlStr.toString().getBytes(StandardCharsets.UTF_8));
                zipOut.closeEntry();

                zipOut.finish();
            }

            System.out.println("文件已成功打包并发送给前端");

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("生成ZIP文件时发生错误: " + e.getMessage());
        }
    }

    private VelocityContext getContext(List<MfDingColumn> mfDingColumns,
                                       Map<String, GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult> resMap,
                                       String className, String tableName) {

        List<Map<String, Object>> columns = new ArrayList<>();
        for (MfDingColumn mfDingColumn : mfDingColumns) {
            HashMap<String, Object> columnMap = new HashMap<>();
            String componentFieldId = mfDingColumn.getComponentFieldId();
            GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult def = resMap.get(componentFieldId);
            if (def == null) {
                continue;
            }
            String fieldId = def.getFieldId();
            columnMap.put("comment", mfDingColumn.getComponentCh());
            columnMap.put("javaFieldName", mfDingColumn.getJavaFieldName());
            columnMap.put("componentFieldId", fieldId);
            if ("TableField".equals(def.getComponentName())) {
                String javaFieldName = mfDingColumn.getJavaFieldName();
                columnMap.put("javaType", StrUtil.format("List<{}>", StrUtil.upperFirst(javaFieldName)));
            } else {
                columnMap.put("javaType", YidaUtil.getComponentType(def.getComponentName()));
            }
            Object props = def.getProps();
            if (props instanceof LinkedTreeMap) {
                LinkedTreeMap<String, Object> propsMap = (LinkedTreeMap) props;
                Object dataSourceObject = propsMap.get("dataSource");
                List<LinkedTreeMap> dataSource=null;
                if (dataSourceObject instanceof List){
                    dataSource = (List<LinkedTreeMap>) dataSourceObject;
                }
//                List<LinkedTreeMap> dataSource = null;
//                try {
//                    dataSource = propsMap.get("dataSource");
//                } catch (Exception e) {
//                    throw new RuntimeException(e);
//                }
                if (dataSource != null) {
                    List<Object> value = dataSource.stream().map(d -> d.get("value")).collect(Collectors.toList());
                    String join = Strings.join(value, ',');
                    columnMap.put("options", join);
                }

            }
            columnMap.put("sqlFieldName", StrUtil.toUnderlineCase(mfDingColumn.getJavaFieldName()));
            String s = dingComponentNameToTableType(def.getComponentName());

            columnMap.put("sqlType", getSqlType(s));
            columns.add(columnMap);
        }
        VelocityContext context = new VelocityContext();
        context.put("className", className);
        context.put("tableNameCh", tableName);
        context.put("columns", columns);
        context.put("tableName", StrUtil.toUnderlineCase(className));
//        context.put("classCommon", classCommon);

        return context;
    }

    private static String getSqlType(String javaType) {
        switch (javaType) {
            case "String":
                return "varchar(255)";
            case "Date":
                return "datetime";
            default:
                return "varchar(255)";
        }
    }

    private static String dingComponentNameToTableType(String componentName) {
        switch (componentName) {
            case "ImageField":
                return "String";
            case "TextField":
                return "String";
            case "DigitalSignatureField":
                return "String";
            case "TextareaField":
                return "String";
            case "Attachment":
                return "String";
            case "DateField":
                return "Date";
            case "EmployeeField":
                return "List<DingPerson>";
            case "NumberField":
                return "String";
            case "TableField":
                return "TableField";
            case "checkboxField":
                return "List<String>";
            default:
                return "String";
        }


    }

    /**
     * 更新表单字段信息
     *
     * @param tableId
     */
    public void headerExcelAndChildrenAndTableName(Long tableId) {
        MfDingTable mfDingTable = mfDingTableMapper.selectById(tableId);
        String accessToken = dingAccessTokenService.getDingAccessToken();
        GetFieldDefByUuidResponseBody formComponentInfo = getFormComponentInfo(accessToken, mfDingTable.getAppType(), mfDingTable.getSystemToken(), mfDingTable.getFormid());
        List<GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult> result = formComponentInfo.getResult();
        ArrayList<MfDingColumn> currentColumnList = new ArrayList<>();
        test(result, currentColumnList, tableId, 0L);
        List<MfDingColumn> originColumnList = mfDingColumnMapper.selectList(new LambdaQueryWrapper<MfDingColumn>().eq(MfDingColumn::getTableId, tableId));
        Map<String, MfDingColumn> currentMap = currentColumnList.stream().collect(Collectors.toMap(d -> d.getComponentFieldId(), d -> d));
        for (MfDingColumn mfDingColumn : originColumnList) {
            boolean b = currentMap.containsKey(mfDingColumn.getComponentFieldId());
            if (!b) {
                mfDingColumnMapper.deleteById(mfDingColumn.getId());
            } else {
                MfDingColumn currentColumn = currentMap.get(mfDingColumn.getComponentFieldId());
                mfDingColumn.setComponentCh(currentColumn.getComponentCh());
                mfDingColumnMapper.updateById(mfDingColumn);
                currentColumnList.remove(currentColumn);
            }
        }
        mfDingColumnMapper.insertBatch(currentColumnList);
    }

    private void test(List<GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult> result, List<MfDingColumn> columnList, Long tableId, Long parentId) {
        for (GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult getFieldDefByUuidResponseBodyResult : result) {
//            HashMap<String, String> mainMap = new LinkedHashMap<>();
            String children = getFieldDefByUuidResponseBodyResult.getChildren();
            String label = (String) (((Map) getFieldDefByUuidResponseBodyResult.getLabel()).get("zh_CN"));
            String fieldId = getFieldDefByUuidResponseBodyResult.getFieldId();
//            mainMap.put("组件中文名", label);
//            mainMap.put("组件属性唯一ID", fieldId);
//            mainMap.put("java类名", "");
            Number number = identifierGenerator.nextId(this);
            long l = number.longValue();
            MfDingColumn mfDingColumn = new MfDingColumn();
            mfDingColumn.setId(l);
            mfDingColumn.setComponentCh(label);
            mfDingColumn.setComponentFieldId(fieldId);
            mfDingColumn.setJavaFieldName("");
            mfDingColumn.setTableId(tableId);
            mfDingColumn.setParentId(parentId);
            columnList.add(mfDingColumn);
            if (children != null) {
                List<GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult> list = JSONUtil.toList(children, GetFieldDefByUuidResponseBody.GetFieldDefByUuidResponseBodyResult.class);
                test(list, columnList, tableId, l);
            }
        }
    }


    @SneakyThrows
    public static GetFieldDefByUuidResponseBody getFormComponentInfo(String accessToken, String appType, String systemToken, String formUuid) {
        GetFieldDefByUuidResponseBody body = new GetFieldDefByUuidResponseBody();
        com.aliyun.dingtalkyida_1_0.Client client = DingdingUtil.createClient();
        com.aliyun.dingtalkyida_1_0.models.GetFieldDefByUuidHeaders getFieldDefByUuidHeaders = new com.aliyun.dingtalkyida_1_0.models.GetFieldDefByUuidHeaders();
        getFieldDefByUuidHeaders.xAcsDingtalkAccessToken = accessToken;
        com.aliyun.dingtalkyida_1_0.models.GetFieldDefByUuidRequest getFieldDefByUuidRequest = new com.aliyun.dingtalkyida_1_0.models.GetFieldDefByUuidRequest()
                .setAppType(appType)
                .setSystemToken(systemToken)
                .setFormUuid(formUuid)
                .setUserId("19155");
        try {
            GetFieldDefByUuidResponse fieldDefByUuidWithOptions = client.getFieldDefByUuidWithOptions(getFieldDefByUuidRequest, getFieldDefByUuidHeaders, new RuntimeOptions());
            body = fieldDefByUuidWithOptions.getBody();
            System.out.println(body);
        } catch (TeaException err) {
            err.printStackTrace();
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
            }

        } catch (Exception _err) {
            _err.printStackTrace();
            TeaException err = new TeaException(_err.getMessage(), _err);
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
            }

        }
        return body;
    }

}
