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
import io.github.mufengzz.yida.entity.DingInstanceValueDto;
import io.github.mufengzz.yida.service.DingAccessTokenService;
import io.github.mufengzz.yida.service.DingClientService;
import io.github.mufengzz.yida.util.ClassUtil;
import io.github.mufengzz.yida.util.YidaUtil;
import lombok.Data;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;


import javax.annotation.Resource;
import java.lang.reflect.Field;
import java.util.*;

/**
 * Classname: DingdingUtil
 * Package: com.fawvw.zhijie.util
 * Description:
 *
 * @author gj
 * Create 2024/9/12 9:15
 * Version 1.0
 */
@Service

public class YidaDataSyncServiceImpl {
    @Resource
    private DingClientService dingClientService;
    @Resource
    private DingAccessTokenService dingAccessTokenService;


    /**
     * 获取钉钉数据，并转换为实体对象
     *
     * @param searchFormDatasResponseBody 钉钉数据查询参数对象
     * @param classes                     实体对象class
     * @param <T>                         实体类型
     * @return 转换后的实体对象列表
     */
    public <T> List<T> transformDataToSimpleEntity(SearchFormDatasResponseBody searchFormDatasResponseBody, Class<T> classes) {
        if (searchFormDatasResponseBody == null) {
            return new ArrayList<>();
        }
        List<SearchFormDatasResponseBody.SearchFormDatasResponseBodyData> formData = searchFormDatasResponseBody.getData();
        Map<String, Field> dingNameWithFieldMap = getDingNameWithFieldMap(classes);
        List<T> test5s = new ArrayList<>();
        for (SearchFormDatasResponseBody.SearchFormDatasResponseBodyData bodyDatum : formData) {
            String instanceValue = bodyDatum.getInstanceValue();
            List<DingInstanceValueDto> list = JSONUtil.toList(instanceValue, DingInstanceValueDto.class);
            Map<String, Class<?>> subClassNameMap = getSubClassNameMap(classes);
            T t = setSimpleObjectFieldValue(list, dingNameWithFieldMap, subClassNameMap, classes);
            setDingBaseEntity(t, "formInstanceId", bodyDatum.getFormInstanceId());
            setDingBaseEntity(t, "dingCreatorUserId", bodyDatum.getCreatorUserId());
            setDingBaseEntity(t, "dingCreatedTime", DateUtil.parse(bodyDatum.getCreatedTimeGMT(), "yyyy-MM-dd'T'HH:mm'Z'"));
            setDingBaseEntity(t, "dingModifyUserId", bodyDatum.getModifierUserId());
            setDingBaseEntity(t, "dingModifyTime", DateUtil.parse(bodyDatum.getModifiedTimeGMT(), "yyyy-MM-dd'T'HH:mm'Z'"));

            test5s.add(t);
        }
        return test5s;
    }


    /**
     * 获取钉钉数据，并转换为实体对象
     *
     * @param searchFormDatasResponseBody 钉钉数据查询参数对象
     * @param classes                     实体对象class
     * @param <T>                         实体类型
     * @return 转换后的实体对象列表
     */
    public <T> List<T> transformDataToOriginalEntity(SearchFormDatasResponseBody searchFormDatasResponseBody, Class<T> classes) {
        if (searchFormDatasResponseBody == null) {
            return new ArrayList<>();
        }
        List<SearchFormDatasResponseBody.SearchFormDatasResponseBodyData> formData = searchFormDatasResponseBody.getData();
        Map<String, Field> dingNameWithFieldMap = getDingNameWithFieldMap(classes);
        List<T> test5s = new ArrayList<>();
        for (SearchFormDatasResponseBody.SearchFormDatasResponseBodyData bodyDatum : formData) {
            String instanceValue = bodyDatum.getInstanceValue();
            List<DingInstanceValueDto> list = JSONUtil.toList(instanceValue, DingInstanceValueDto.class);
            Map<String, Class<?>> subClassNameMap = getSubClassNameMap(classes);
            T t = setOriginalObjectFieldValue(list, dingNameWithFieldMap, subClassNameMap, classes);
            setDingBaseEntity(t, "formInstanceId", bodyDatum.getFormInstanceId());
            setDingBaseEntity(t, "dingCreatorUserId", bodyDatum.getCreatorUserId());
            setDingBaseEntity(t, "dingCreatedTime", DateUtil.parse(bodyDatum.getCreatedTimeGMT(), "yyyy-MM-dd'T'HH:mm'Z'"));
            setDingBaseEntity(t, "dingModifyUserId", bodyDatum.getModifierUserId());
            setDingBaseEntity(t, "dingModifyTime", DateUtil.parse(bodyDatum.getModifiedTimeGMT(), "yyyy-MM-dd'T'HH:mm'Z'"));

            test5s.add(t);
        }
        return test5s;
    }

    /**
     * 为对象的父类赋值
     *
     * @param object
     * @param filedName
     * @param value
     * @param <T>
     */
    @SneakyThrows
    public static <T> void setDingBaseEntity(T object, String filedName, Object value) {
        Class<?> aClass = object.getClass();
        Class<?> superclass = aClass.getSuperclass();
        Field field = superclass.getDeclaredField(filedName);
        field.setAccessible(true);
        field.set(object, value);
    }

    /**
     * 将表单Instance数据转换为实体类对象
     *
     * @param list                 钉钉实例数据列表
     * @param dingNameWithFieldMap 钉钉字段名与Java字段的映射
     * @param subClassNameMap      子类名称映射
     * @param classes              实体类Class对象
     * @param <T>                  实体类型
     * @return 转换后的实体对象
     */
    @SneakyThrows
    public static <T> T setOriginalObjectFieldValue(List<DingInstanceValueDto> list, Map<String, Field> dingNameWithFieldMap, Map<String, Class<?>> subClassNameMap, Class<T> classes) {
        T t = classes.newInstance();
        for (DingInstanceValueDto dingInstanceValueDto : list) {
            String fieldId = dingInstanceValueDto.getFieldId();
            String componentName = dingInstanceValueDto.getComponentName();
            Object fieldDataObject = dingInstanceValueDto.getFieldData();
            Field field = dingNameWithFieldMap.get(fieldId);
            if (field == null) {
                continue;
            }
            if (((JSONObject) dingInstanceValueDto.getFieldData()).size() == 0) {
                continue;
            }
            Object fieldData2 = dingInstanceValueDto.getFieldData();
            Class<?> javaType = YidaUtil.getComponentClass(componentName);
            Object o;
            if (fieldData2 instanceof Collection) {
                Collection fieldDataObject1 = (Collection) fieldDataObject;
                o = BeanUtil.copyToList(fieldDataObject1, javaType);
            } else {
                o = BeanUtil.copyProperties(fieldDataObject, javaType);
            }

            field.setAccessible(true);
            if (componentName.equals("TableField")) {

                Map<String, Object> fieldDataOb = (Map) fieldDataObject;
                JSONArray o3 = (JSONArray) fieldDataOb.get("value");
                List<Object> objects = new ArrayList<>();
                String fieldName = field.getName();
                Class<?> aClass = subClassNameMap.get(fieldName);
                Map<String, Field> dingNameWithFieldMap1 = getDingNameWithFieldMap(aClass);
                for (Object object : o3) {
                    List<DingInstanceValueDto> dingInstanceValueDtos = JSONUtil.toList((JSONArray) object, DingInstanceValueDto.class);
                    Object o1 = setOriginalObjectFieldValue(dingInstanceValueDtos, dingNameWithFieldMap1, subClassNameMap, aClass);
                    objects.add(o1);
                }
                field.set(t, objects);
                continue;
            }
            field.set(t, o);


        }
        return t;
    }

    /**
     * 将表单Instance数据转换为实体类对象
     *
     * @param list                 钉钉实例数据列表
     * @param dingNameWithFieldMap 钉钉字段名与Java字段的映射
     * @param subClassNameMap      子类名称映射
     * @param classes              实体类Class对象
     * @param <T>                  实体类型
     * @return 转换后的实体对象
     */
    @SneakyThrows
    public static <T> T setSimpleObjectFieldValue(List<DingInstanceValueDto> list, Map<String, Field> dingNameWithFieldMap, Map<String, Class<?>> subClassNameMap, Class<T> classes) {
        T t = classes.newInstance();
        for (DingInstanceValueDto dingInstanceValueDto : list) {
            String fieldId = dingInstanceValueDto.getFieldId();
            String componentName = dingInstanceValueDto.getComponentName();
            JSONObject fieldDataObject = dingInstanceValueDto.getFieldData();
            Field field = dingNameWithFieldMap.get(fieldId);
            if (field == null) {
                continue;
            }
            if (fieldDataObject == null) {
                continue;
            }
            if (((JSONObject) dingInstanceValueDto.getFieldData()).size() == 0) {
                continue;
            }
            Object fieldData2 = dingInstanceValueDto.getFieldData();
            Class<?> javaType = YidaUtil.getComponentClass(componentName);
            //检查组件类型是否只有一个属性。
            Object o;
            if (fieldData2 instanceof Collection) {
                Collection fieldDataObject1 = (Collection) fieldDataObject;
                o = BeanUtil.copyToList(fieldDataObject1, javaType);
            } else {
                o = BeanUtil.copyProperties(fieldDataObject, javaType);
            }

            Field[] declaredFields = javaType.getDeclaredFields();
            if (declaredFields.length == 1) {
                Field fieldClass = declaredFields[0];
                boolean basicTypeOrList = ClassUtil.isBasicTypeOrList(fieldClass);
                if (basicTypeOrList) {
                    o = fieldDataObject.get("value");
//                    if (o instanceof Collection) {
//                        Collection fieldDataObject1 = (Collection) o;
//                        o = BeanUtil.copyToList(fieldDataObject1, Object.class);
//                    }
                }
            }


            field.setAccessible(true);
            if (componentName.equals("TableField")) {

                Map<String, Object> fieldDataOb = (Map) fieldDataObject;
                JSONArray o3 = (JSONArray) fieldDataOb.get("value");
                List<Object> objects = new ArrayList<>();
                String fieldName = field.getName();
                Class<?> aClass = subClassNameMap.get(fieldName);
                Map<String, Field> dingNameWithFieldMap1 = getDingNameWithFieldMap(aClass);
                for (Object object : o3) {
                    List<DingInstanceValueDto> dingInstanceValueDtos = JSONUtil.toList((JSONArray) object, DingInstanceValueDto.class);
                    Object o1 = setSimpleObjectFieldValue(dingInstanceValueDtos, dingNameWithFieldMap1, subClassNameMap, aClass);
                    objects.add(o1);
                }
                field.set(t, objects);
                continue;
            }
            field.set(t, o);


        }
        return t;
    }


    /**
     * 获取类下子类的小驼峰名称与类的映射
     *
     * @param classes 目标类的Class对象
     * @param <T>     目标类型
     * @return 子类名称与Class对象的映射
     */
    public static <T> Map<String, Class<?>> getSubClassNameMap(Class<T> classes) {
        HashMap<String, Class<?>> stringClassHashMap = new HashMap<>();
        for (Class<?> aClass : classes.getClasses()) {
            String name = aClass.getName();
            String s = StrUtil.subAfter(name, "$", true);
            stringClassHashMap.put(StrUtil.lowerFirst(s), aClass);
        }
        return stringClassHashMap;
    }

    /**
     * 获取钉钉注解上的钉钉原始字段名与java字段名映射
     *
     * @param classes 目标类的Class对象
     * @param <T>     目标类型
     * @return 钉钉字段名与Java Field对象的映射
     */
    public static <T> Map<String, Field> getDingNameWithFieldMap(Class<T> classes) {
        Field[] declaredFields = classes.getDeclaredFields();
        HashMap<String, Field> dingNameWithFieldHashMap = new HashMap<>();
        for (Field declaredField : declaredFields) {
            DingFieldName annotation = declaredField.getAnnotation(DingFieldName.class);
            String value = annotation.value();
            declaredField.setAccessible(true);
            dingNameWithFieldHashMap.put(value, declaredField);
        }
        return dingNameWithFieldHashMap;
    }


    /**
     * 查询钉钉表单数据
     *
     * @param searchFormDatasRequest 钉钉表单数据查询请求对象
     * @return 钉钉表单数据响应体
     */
    public SearchFormDatasResponseBody queryTableData(SearchFormDatasRequest searchFormDatasRequest) {
        SearchFormDatasResponseBody data = null;
        com.aliyun.dingtalkyida_1_0.Client client = dingClientService.yidaClient();
        SearchFormDatasHeaders searchFormDatasHeaders = new SearchFormDatasHeaders();
        searchFormDatasHeaders.xAcsDingtalkAccessToken = dingAccessTokenService.getDingAccessToken();
//        SearchFormDatasRequest searchFormDatasRequest = new SearchFormDatasRequest()
//                .setAppType("APP_UFGCAGEO7WPJ5TN8ALIM")
//                .setSystemToken("3L966J71LMY22HUT6PBMA8SPWWWS2XM05GO6L2")
//                .setUserId("19155")
//                .setLanguage("zh_CN")
//                .setFormUuid("FORM-QQ866JB19JB7X5SXC487K7ZLAAW02DJBFUSCL0")
//                .setSearchFieldJson("{\"textField_jcr0069m\":\"danhang\",\"textareaField_jcr0069n\":\"duohang\",\"numberField_jcr0069o\":[\"1\",\"10\"],\"radioField_jcr0069p\":\"选项一\",\"selectField_jcr0069q\":\"选项一\",\"checkboxField_jcr0069r\":[\"选项二\"],\"multiSelectField_jcr0069s\":[\"选项二\",\"选项三\"],\"dateField_jcr0069t\":[1514736000000,1517414399000],\"cascadeDate_jcr0069u\":[[1514736000000,1517414399000],[1514736000000,1517414399000]],\"employeeField_jcr0069x\":[\"xxxxx\"],\"citySelectField_jcr0069y\":[\"110000\",\"110100\",\"110101\"],\"departmentField_jcr0069z\":1123456,\"cascadeSelectField_jcr006a0\":[\"part\",\"part_b\"],\"tableField_jcr006a1\":\"明细数据\"}")
//                .setCurrentPage(1)
//                .setPageSize(10)
//                .setOriginatorId("1731111122223332")
//                .setCreateFromTimeGMT("2018-01-01")
//                .setCreateToTimeGMT("2018-02-01")
//                .setModifiedFromTimeGMT("2018-01-01")
//                .setModifiedToTimeGMT("2018-02-01")
//                .setDynamicOrder("{\"textField_lfbv1t4b\":\"-\"}")
        ;
        try {
            SearchFormDatasResponse searchFormDatasResponse = client.searchFormDatasWithOptions(searchFormDatasRequest, searchFormDatasHeaders, new RuntimeOptions());
            data = searchFormDatasResponse.getBody();


//            System.out.println(data);
//            String instanceValue = data.get(0).getInstanceValue();
//            List<Map> list = JSONUtil.toList(instanceValue, Map.class);
//            collect = list.stream().map(d -> (String) (d.get("fieldId"))).collect(Collectors.toList());
//            System.out.println(collect);
        } catch (TeaException err) {
            err.printStackTrace();
            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
                // err 中含有 code 和 message 属性，可帮助开发定位问题
            }

        } catch (Exception _err) {
            _err.printStackTrace();
            throw new RuntimeException(_err);
//            _err.printStackTrace();
//            TeaException err = new TeaException(_err.getMessage(), _err);
//            if (!com.aliyun.teautil.Common.empty(err.code) && !com.aliyun.teautil.Common.empty(err.message)) {
//                // err 中含有 code 和 message 属性，可帮助开发定位问题
//            }

        }
        return data;
    }

    @SneakyThrows
    public GetFieldDefByUuidResponseBody getFormComponentInfo(String accessToken, String appType, String systemToken, String formUuid) {
        GetFieldDefByUuidResponseBody body = new GetFieldDefByUuidResponseBody();
        com.aliyun.dingtalkyida_1_0.Client client = dingClientService.yidaClient();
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


    @Data
    public static class TokenData {
        private String token;
        private Date date;
    }
}
