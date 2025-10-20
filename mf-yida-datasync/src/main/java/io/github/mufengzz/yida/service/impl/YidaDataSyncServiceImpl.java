package io.github.mufengzz.yida.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.aliyun.dingtalkyida_1_0.models.*;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import io.github.mufengzz.yida.annotation.DingFieldName;
import io.github.mufengzz.yida.entity.DingBaseEntity;
import io.github.mufengzz.yida.entity.DingInstanceValueDto;
import io.github.mufengzz.yida.service.DingAccessTokenService;
import io.github.mufengzz.yida.service.DingClientService;
import io.github.mufengzz.yida.util.ClassUtil;
import io.github.mufengzz.yida.util.YidaUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;

/**
 * 宜搭数据同步服务实现类
 * <p>
 * 提供钉钉宜搭表单数据的查询、转换和同步功能。
 * 支持将钉钉表单数据转换为Java实体对象，包括简化模式和原始模式两种转换方式。
 * </p>
 *
 * @author gj
 * @version 1.0
 * @since 2024/9/12
 */
@Slf4j
@Service
public class YidaDataSyncServiceImpl {

    /**
     * 钉钉时间格式常量
     */
    private static final String DING_DATE_TIME_FORMAT = "yyyy-MM-dd'T'HH:mm'Z'";

    /**
     * 表格字段组件名称
     */
    private static final String TABLE_FIELD_COMPONENT = "TableField";

    /**
     * 字段值的键名
     */
    private static final String FIELD_VALUE_KEY = "value";

    @Resource
    private DingClientService dingClientService;

    @Resource
    private DingAccessTokenService dingAccessTokenService;


    /**
     * 将钉钉表单数据转换为简化的实体对象列表
     * <p>
     * 简化模式会自动提取组件中的value字段，使实体对象更简洁。
     * 适用于不需要保留完整钉钉组件结构的场景。
     * </p>
     *
     * @param searchFormDatasResponseBody 钉钉表单数据查询响应体
     * @param classes                     目标实体类的Class对象
     * @param <T>                         实体类型泛型
     * @return 转换后的实体对象列表，如果响应体为空则返回空列表
     */
    public <T> List<T> transformDataToSimpleEntity(SearchFormDatasResponseBody searchFormDatasResponseBody, Class<T> classes) {
        if (searchFormDatasResponseBody == null) {
            return new ArrayList<>();
        }

        List<SearchFormDatasResponseBody.SearchFormDatasResponseBodyData> formData = searchFormDatasResponseBody.getData();
        Map<String, Field> dingNameWithFieldMap = getDingNameWithFieldMap(classes);
        Map<String, Class<?>> subClassNameMap = getSubClassNameMap(classes);
        List<T> resultList = new ArrayList<>();

        for (SearchFormDatasResponseBody.SearchFormDatasResponseBodyData bodyDatum : formData) {
            String instanceValue = bodyDatum.getInstanceValue();
            List<DingInstanceValueDto> instanceValueList = JSONUtil.toList(instanceValue, DingInstanceValueDto.class);

            // 转换实例数据为实体对象
            T entity = setSimpleObjectFieldValue(instanceValueList, dingNameWithFieldMap, subClassNameMap, classes);

            // 设置钉钉基础字段
            fillDingBaseFields(entity, bodyDatum);

            resultList.add(entity);
        }

        return resultList;
    }


    /**
     * 将钉钉表单数据转换为原始的实体对象列表
     * <p>
     * 原始模式会保留完整的钉钉组件结构，包括所有原始字段。
     * 适用于需要保留完整钉钉数据结构的场景。
     * </p>
     *
     * @param searchFormDatasResponseBody 钉钉表单数据查询响应体
     * @param classes                     目标实体类的Class对象
     * @param <T>                         实体类型泛型
     * @return 转换后的实体对象列表，如果响应体为空则返回空列表
     */
    public <T> List<T> transformDataToOriginalEntity(SearchFormDatasResponseBody searchFormDatasResponseBody, Class<T> classes) {
        if (searchFormDatasResponseBody == null) {
            return new ArrayList<>();
        }

        List<SearchFormDatasResponseBody.SearchFormDatasResponseBodyData> formData = searchFormDatasResponseBody.getData();
        Map<String, Field> dingNameWithFieldMap = getDingNameWithFieldMap(classes);
        Map<String, Class<?>> subClassNameMap = getSubClassNameMap(classes);
        List<T> resultList = new ArrayList<>();

        for (SearchFormDatasResponseBody.SearchFormDatasResponseBodyData bodyDatum : formData) {
            String instanceValue = bodyDatum.getInstanceValue();
            List<DingInstanceValueDto> instanceValueList = JSONUtil.toList(instanceValue, DingInstanceValueDto.class);

            // 转换实例数据为实体对象
            T entity = setOriginalObjectFieldValue(instanceValueList, dingNameWithFieldMap, subClassNameMap, classes);

            // 设置钉钉基础字段
            fillDingBaseFields(entity, bodyDatum);

            resultList.add(entity);
        }

        return resultList;
    }

    /**
     * 填充钉钉基础字段到实体对象
     * <p>
     * 包括表单实例ID、创建人、创建时间、修改人、修改时间等基础字段
     * </p>
     *
     * @param entity    目标实体对象
     * @param bodyDatum 钉钉表单数据响应体数据项
     * @param <T>       实体类型泛型
     */
    private <T> void fillDingBaseFields(T entity, SearchFormDatasResponseBody.SearchFormDatasResponseBodyData bodyDatum) {
        
        setDingBaseEntity(entity, "formInstanceId", bodyDatum.getFormInstanceId());
        setDingBaseEntity(entity, "dingCreatorUserId", bodyDatum.getCreatorUserId());
        setDingBaseEntity(entity, "dingCreatedTime", DateUtil.parse(bodyDatum.getCreatedTimeGMT(), DING_DATE_TIME_FORMAT));
        setDingBaseEntity(entity, "dingModifyUserId", bodyDatum.getModifierUserId());
        setDingBaseEntity(entity, "dingModifyTime", DateUtil.parse(bodyDatum.getModifiedTimeGMT(), DING_DATE_TIME_FORMAT));
    }

    /**
     * 为实体对象的父类字段赋值
     * <p>
     * 通过反射机制设置实体对象父类中的字段值，主要用于设置钉钉基础字段
     * </p>
     *
     * @param object    目标实体对象
     * @param fieldName 父类中的字段名称
     * @param value     要设置的字段值
     * @param <T>       实体类型泛型
     */
    @SneakyThrows
    public static <T> void setDingBaseEntity(T object, String fieldName, Object value) {
        Class<?> entityClass = object.getClass();
        Class<?> superClass = entityClass.getSuperclass();
        Field field = superClass.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    /**
     * 将钉钉表单实例数据转换为原始实体类对象（保留完整组件结构）
     * <p>
     * 递归处理表单数据，保留钉钉组件的完整结构信息。
     * 对于表格字段（TableField），会递归处理子表数据。
     * </p>
     *
     * @param instanceValueList    钉钉实例数据列表
     * @param dingNameWithFieldMap 钉钉字段ID与Java字段的映射
     * @param subClassNameMap      子类名称映射（用于表格字段的嵌套类处理）
     * @param classes              目标实体类Class对象
     * @param <T>                  实体类型泛型
     * @return 转换后的实体对象
     */
    @SneakyThrows
    public static <T> T setOriginalObjectFieldValue(List<DingInstanceValueDto> instanceValueList,
                                                      Map<String, Field> dingNameWithFieldMap,
                                                      Map<String, Class<?>> subClassNameMap,
                                                      Class<T> classes) {
        T entity = classes.newInstance();

        for (DingInstanceValueDto instanceValueDto : instanceValueList) {
            String fieldId = instanceValueDto.getFieldId();
            String componentName = instanceValueDto.getComponentName();
            Object fieldDataObject = instanceValueDto.getFieldData();

            // 获取对应的Java字段
            Field field = dingNameWithFieldMap.get(fieldId);
            if (field == null) {
                continue;
            }

            // 跳过空数据
            if (fieldDataObject == null || ((JSONObject) fieldDataObject).size() == 0) {
                continue;
            }

            // 处理表格字段（嵌套数据）
            if (TABLE_FIELD_COMPONENT.equals(componentName)) {
                handleTableField(entity, field, fieldDataObject, subClassNameMap, dingNameWithFieldMap);
                continue;
            }

            // 处理普通字段
            Class<?> componentClass = YidaUtil.getComponentClass(componentName);
            Object fieldValue = convertFieldData(fieldDataObject, componentClass);

            field.setAccessible(true);
            field.set(entity, fieldValue);
        }

        return entity;
    }

    /**
     * 处理表格字段的数据转换
     *
     * @param entity               目标实体对象
     * @param field                表格字段
     * @param fieldDataObject      字段数据对象
     * @param subClassNameMap      子类名称映射
     * @param dingNameWithFieldMap 钉钉字段映射
     * @param <T>                  实体类型泛型
     */
    @SneakyThrows
    @SuppressWarnings("unchecked")
    private static <T> void handleTableField(T entity,
                                              Field field,
                                              Object fieldDataObject,
                                              Map<String, Class<?>> subClassNameMap,
                                              Map<String, Field> dingNameWithFieldMap) {
        Map<String, Object> tableFieldMap = (Map<String, Object>) fieldDataObject;
        JSONArray tableDataArray = (JSONArray) tableFieldMap.get(FIELD_VALUE_KEY);
        List<Object> tableDataList = new ArrayList<>();

        String fieldName = field.getName();
        Class<?> tableItemClass = subClassNameMap.get(fieldName);
        Map<String, Field> tableFieldMapping = getDingNameWithFieldMap(tableItemClass);

        for (Object rowData : tableDataArray) {
            List<DingInstanceValueDto> rowValueList = JSONUtil.toList((JSONArray) rowData, DingInstanceValueDto.class);
            Object rowEntity = setOriginalObjectFieldValue(rowValueList, tableFieldMapping, subClassNameMap, tableItemClass);
            tableDataList.add(rowEntity);
        }

        field.setAccessible(true);
        field.set(entity, tableDataList);
    }

    /**
     * 转换字段数据为目标类型
     *
     * @param fieldDataObject 原始字段数据对象
     * @param targetClass     目标类型Class
     * @return 转换后的对象
     */
    private static Object convertFieldData(Object fieldDataObject, Class<?> targetClass) {
        if (fieldDataObject instanceof Collection) {
            return BeanUtil.copyToList((Collection<?>) fieldDataObject, targetClass);
        } else {
            return BeanUtil.copyProperties(fieldDataObject, targetClass);
        }
    }

    /**
     * 将钉钉表单实例数据转换为简化实体类对象（仅提取value值）
     * <p>
     * 简化模式会自动提取组件中的value字段，使数据结构更简洁。
     * 对于只有一个字段且为基本类型或List的组件，会直接提取value值。
     * 对于表格字段（TableField），会递归处理子表数据。
     * </p>
     *
     * @param instanceValueList    钉钉实例数据列表
     * @param dingNameWithFieldMap 钉钉字段ID与Java字段的映射
     * @param subClassNameMap      子类名称映射（用于表格字段的嵌套类处理）
     * @param classes              目标实体类Class对象
     * @param <T>                  实体类型泛型
     * @return 转换后的实体对象
     */
    @SneakyThrows
    public static <T> T setSimpleObjectFieldValue(List<DingInstanceValueDto> instanceValueList,
                                                    Map<String, Field> dingNameWithFieldMap,
                                                    Map<String, Class<?>> subClassNameMap,
                                                    Class<T> classes) {
        T entity = classes.newInstance();

        for (DingInstanceValueDto instanceValueDto : instanceValueList) {
            String fieldId = instanceValueDto.getFieldId();
            String componentName = instanceValueDto.getComponentName();
            JSONObject fieldDataObject = instanceValueDto.getFieldData();

            // 获取对应的Java字段
            Field field = dingNameWithFieldMap.get(fieldId);
            if (field == null) {
                continue;
            }

            // 跳过空数据
            if (fieldDataObject == null || fieldDataObject.size() == 0) {
                continue;
            }

            // 处理表格字段（嵌套数据）
            if (TABLE_FIELD_COMPONENT.equals(componentName)) {
                handleSimpleTableField(entity, field, fieldDataObject, subClassNameMap, dingNameWithFieldMap);
                continue;
            }

            // 处理普通字段
            Class<?> componentClass = YidaUtil.getComponentClass(componentName);
            Object fieldValue = convertFieldData(fieldDataObject, componentClass);

            // 如果组件只有一个字段且为基本类型或List，直接提取value值
            Field[] componentFields = componentClass.getDeclaredFields();
            if (componentFields.length == 1) {
                Field singleField = componentFields[0];
                if (ClassUtil.isBasicTypeOrList(singleField)) {
                    fieldValue = fieldDataObject.get(FIELD_VALUE_KEY);
                }
            }

            field.setAccessible(true);
            field.set(entity, fieldValue);
        }

        return entity;
    }

    /**
     * 处理表格字段的简化数据转换
     *
     * @param entity               目标实体对象
     * @param field                表格字段
     * @param fieldDataObject      字段数据对象
     * @param subClassNameMap      子类名称映射
     * @param dingNameWithFieldMap 钉钉字段映射
     * @param <T>                  实体类型泛型
     */
    @SneakyThrows
    @SuppressWarnings("unchecked")
    private static <T> void handleSimpleTableField(T entity,
                                                    Field field,
                                                    Object fieldDataObject,
                                                    Map<String, Class<?>> subClassNameMap,
                                                    Map<String, Field> dingNameWithFieldMap) {
        Map<String, Object> tableFieldMap = (Map<String, Object>) fieldDataObject;
        JSONArray tableDataArray = (JSONArray) tableFieldMap.get(FIELD_VALUE_KEY);
        List<Object> tableDataList = new ArrayList<>();

        String fieldName = field.getName();
        Class<?> tableItemClass = subClassNameMap.get(fieldName);
        Map<String, Field> tableFieldMapping = getDingNameWithFieldMap(tableItemClass);

        for (Object rowData : tableDataArray) {
            List<DingInstanceValueDto> rowValueList = JSONUtil.toList((JSONArray) rowData, DingInstanceValueDto.class);
            Object rowEntity = setSimpleObjectFieldValue(rowValueList, tableFieldMapping, subClassNameMap, tableItemClass);
            tableDataList.add(rowEntity);
        }

        field.setAccessible(true);
        field.set(entity, tableDataList);
    }


    /**
     * 获取类中所有内部类的映射关系
     * <p>
     * 将内部类名称转换为小驼峰格式，并映射到对应的Class对象。
     * 主要用于处理表格字段中的嵌套类。
     * </p>
     *
     * @param classes 目标类的Class对象
     * @param <T>     目标类型泛型
     * @return 内部类名称（小驼峰）与Class对象的映射
     */
    public static <T> Map<String, Class<?>> getSubClassNameMap(Class<T> classes) {
        Map<String, Class<?>> subClassMap = new HashMap<>();
        for (Class<?> innerClass : classes.getClasses()) {
            String fullName = innerClass.getName();
            // 提取$符号后的简单类名
            String simpleName = StrUtil.subAfter(fullName, "$", true);
            // 转换为小驼峰格式
            String camelCaseName = StrUtil.lowerFirst(simpleName);
            subClassMap.put(camelCaseName, innerClass);
        }
        return subClassMap;
    }

    /**
     * 获取类中钉钉字段ID与Java字段的映射关系
     * <p>
     * 通过@DingFieldName注解获取钉钉字段ID，建立与Java字段的映射。
     * 用于在数据转换时快速定位目标字段。
     * </p>
     *
     * @param classes 目标类的Class对象
     * @param <T>     目标类型泛型
     * @return 钉钉字段ID与Java Field对象的映射
     */
    public static <T> Map<String, Field> getDingNameWithFieldMap(Class<T> classes) {
        Field[] declaredFields = classes.getDeclaredFields();
        Map<String, Field> fieldMapping = new HashMap<>();

        for (Field field : declaredFields) {
            DingFieldName annotation = field.getAnnotation(DingFieldName.class);
            if (annotation != null) {
                String dingFieldId = annotation.value();
                field.setAccessible(true);
                fieldMapping.put(dingFieldId, field);
            }
        }

        return fieldMapping;
    }


    /**
     * 查询钉钉表单数据
     * <p>
     * 调用钉钉宜搭API查询表单数据，支持多种查询条件。
     * 包括分页、时间范围、字段筛选、动态排序等功能。
     * </p>
     *
     * @param searchFormDatasRequest 钉钉表单数据查询请求对象
     * @return 钉钉表单数据响应体，查询失败时返回null
     */
    public SearchFormDatasResponseBody queryTableData(SearchFormDatasRequest searchFormDatasRequest) {
        try {
            com.aliyun.dingtalkyida_1_0.Client client = dingClientService.yidaClient();

            // 设置请求头，包含访问令牌
            SearchFormDatasHeaders searchFormDatasHeaders = new SearchFormDatasHeaders();
            searchFormDatasHeaders.xAcsDingtalkAccessToken = dingAccessTokenService.getDingAccessToken();

            // 执行查询请求
            SearchFormDatasResponse searchFormDatasResponse = client.searchFormDatasWithOptions(
                    searchFormDatasRequest,
                    searchFormDatasHeaders,
                    new RuntimeOptions()
            );

            return searchFormDatasResponse.getBody();

        } catch (TeaException err) {
            log.error("查询钉钉表单数据失败，错误代码: {}, 错误信息: {}", err.code, err.message, err);
            return null;
        } catch (Exception ex) {
            log.error("查询钉钉表单数据时发生异常", ex);
            throw new RuntimeException("查询钉钉表单数据失败", ex);
        }
    }

    /**
     * 获取表单组件定义信息
     * <p>
     * 根据表单UUID查询表单的字段定义和组件配置信息。
     * 用于获取表单的结构和字段类型等元数据。
     * </p>
     *
     * @param accessToken 钉钉访问令牌
     * @param appType     应用类型
     * @param systemToken 系统令牌
     * @param formUuid    表单UUID
     * @return 表单字段定义响应体，查询失败时返回空对象
     */
    public GetFieldDefByUuidResponseBody getFormComponentInfo(String accessToken,
                                                               String appType,
                                                               String systemToken,
                                                               String formUuid) {
        try {
            com.aliyun.dingtalkyida_1_0.Client client = dingClientService.yidaClient();

            // 设置请求头
            GetFieldDefByUuidHeaders getFieldDefByUuidHeaders = new GetFieldDefByUuidHeaders();
            getFieldDefByUuidHeaders.xAcsDingtalkAccessToken = accessToken;

            // 构建请求对象
            GetFieldDefByUuidRequest getFieldDefByUuidRequest = new GetFieldDefByUuidRequest()
                    .setAppType(appType)
                    .setSystemToken(systemToken)
                    .setFormUuid(formUuid)
                    .setUserId("19155");

            // 执行查询请求
            GetFieldDefByUuidResponse response = client.getFieldDefByUuidWithOptions(
                    getFieldDefByUuidRequest,
                    getFieldDefByUuidHeaders,
                    new RuntimeOptions()
            );

            GetFieldDefByUuidResponseBody body = response.getBody();
            log.info("成功获取表单组件信息，表单UUID: {}", formUuid);
            return body;

        } catch (TeaException err) {
            log.error("获取表单组件信息失败，错误代码: {}, 错误信息: {}", err.code, err.message, err);
            return new GetFieldDefByUuidResponseBody();
        } catch (Exception ex) {
            log.error("获取表单组件信息时发生异常，表单UUID: {}", formUuid, ex);
            return new GetFieldDefByUuidResponseBody();
        }
    }
}
