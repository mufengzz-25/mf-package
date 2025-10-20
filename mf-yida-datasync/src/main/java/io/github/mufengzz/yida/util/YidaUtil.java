package io.github.mufengzz.yida.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasHeaders;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasRequest;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasResponse;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasResponseBody;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import io.github.mufengzz.yida.annotation.DingFieldName;
import io.github.mufengzz.yida.entity.DingInstanceValueDto;
import io.github.mufengzz.yida.entity.component.*;
import io.github.mufengzz.yida.service.DingAccessTokenService;
import io.github.mufengzz.yida.service.DingClientService;
import io.github.mufengzz.yida.service.impl.YidaDataSyncServiceImpl;
import lombok.SneakyThrows;
import org.springframework.beans.BeansException;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;

@Component
public class YidaUtil implements ApplicationContextAware {

//    private static DingClientService clientService=SpringUtil.getBean("dingClientService");
//    private static DingAccessTokenService dingAccessTokenService= SpringUtil.getBean("dingAccessTokenService");
    private static DingClientService clientService;
    private static DingAccessTokenService dingAccessTokenService;
    private static YidaDataSyncServiceImpl yidaDataSyncService;

    /**
     * 钉钉数据标准请求体
     *
     * @param appToken 应用标识
     * @param systemToken 系统标识
     * @param formId 表单ID
     * @return 钉钉表单数据查询请求对象
     */
    private SearchFormDatasRequest dingStandardRequest(String appToken, String systemToken, String formId) {
        SearchFormDatasRequest searchFormDatasRequest = new SearchFormDatasRequest();
        searchFormDatasRequest.setAppType(appToken);
//        searchFormDatasRequest.setCreateFromTimeGMT();
//        searchFormDatasRequest.setCreateToTimeGMT();
//        searchFormDatasRequest.setCurrentPage(page);
        searchFormDatasRequest.setDynamicOrder("{\"gmt_create\":\"+\"}");
        searchFormDatasRequest.setFormUuid(formId);
        searchFormDatasRequest.setLanguage("zh_CN");
//        searchFormDatasRequest.setModifiedFromTimeGMT();
//        searchFormDatasRequest.setModifiedToTimeGMT();
//        searchFormDatasRequest.setOriginatorId();
//        searchFormDatasRequest.setPageSize(size);
//        searchFormDatasRequest.setSearchFieldJson();
        searchFormDatasRequest.setSystemToken(systemToken);
        searchFormDatasRequest.setUserId("19155");
        return searchFormDatasRequest;
    }
    /**
     * 查询钉钉表单数据
     * @param searchFormDatasRequest
     * @return
     */
    public static SearchFormDatasResponseBody queryTableData(SearchFormDatasRequest searchFormDatasRequest) {
        SearchFormDatasResponseBody data = null;
        com.aliyun.dingtalkyida_1_0.Client client = clientService.yidaClient();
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


//
//    public static String getJavaTypeName(String componentType){
//        // 如果传入为空，直接返回
//        if (componentType == null || componentType.isEmpty()) {
//            return componentType;
//        }
//
//        // 判断是否属于 BaseStringValueField (只有 String value 属性)
//        if ("CC_ChineseIdField".equals(componentType) ||
//            "TextField".equals(componentType) ||
//            "DigitalSignatureField".equals(componentType) ||
//            "TextareaField".equals(componentType) ||
//            "EditorField".equals(componentType) ||
//            "RateField".equals(componentType) ||
//            "CC_PhoneNumberField".equals(componentType) ||
//            "NumberField".equals(componentType) ||
//            "SerialNumberField".equals(componentType)) {
//            return "BaseStringValueField";
//        }
//
//        // 判断是否属于 BaseListStringValueField (只有 List<String> value 属性)
//        if ("CheckboxField".equals(componentType) ||
//            "MultiSelectField".equals(componentType)) {
//            return "BaseListStringValueField";
//        }
//
//        // 判断是否属于 BaseTextValueField (有 text 和 value 属性)
//        if ("RadioField".equals(componentType) ||
//            "SelectField".equals(componentType)) {
//            return "BaseTextValueField";
//        }
//
//        // 判断是否属于 BaseFileField (文件相关的6个属性)
//        if ("AttachmentField".equals(componentType) ||
//            "ImageField".equals(componentType)) {
//            return "BaseFileField";
//        }
//
//        // 默认返回原类名
//        return componentType;
//    }
//
//    public static Class<?> getJavaType(String componentType){
//        // 如果传入为空，直接返回
//        if (componentType == null || componentType.isEmpty()) {
//            return Object.class ;
//        }
//
//        // 判断是否属于 BaseStringValueField (只有 String value 属性)
//        if ("CC_ChineseIdField".equals(componentType) ||
//                "TextField".equals(componentType) ||
//                "DigitalSignatureField".equals(componentType) ||
//                "TextareaField".equals(componentType) ||
//                "EditorField".equals(componentType) ||
//                "RateField".equals(componentType) ||
//                "CC_PhoneNumberField".equals(componentType) ||
//                "NumberField".equals(componentType) ||
//                "SerialNumberField".equals(componentType)) {
//
//            return BaseStringValueField.class;
//        }
//
//        // 判断是否属于 BaseListStringValueField (只有 List<String> value 属性)
//        if ("CheckboxField".equals(componentType) ||
//                "MultiSelectField".equals(componentType)) {
//            return BaseListStringValueField.class;
//        }
//
//        // 判断是否属于 BaseTextValueField (有 text 和 value 属性)
//        if ("RadioField".equals(componentType) ||
//                "SelectField".equals(componentType)) {
//            return BaseTextValueField.class;
//        }
//
//        // 判断是否属于 BaseFileField (文件相关的6个属性)
//        if ("AttachmentField".equals(componentType) ||
//                "ImageField".equals(componentType)) {
//            return BaseFileField.class;
//        }
//        if ("EmployeeField".equals(componentType)){
//            return EmployeeField.class;
//        }
//        if ("DateField".equals(componentType)){
//            return DateField.class;
//        }
//        if ("CascadeDateField".equals(componentType)){
//            return CascadeDateField.class;
//        }
//        if ("DepartmentSelectField".equals(componentType)){
//            return DepartmentSelectField.class;
//        }
//        if ("AssociationFormField".equals(componentType)){
//            return AssociationFormField.class;
//        }
//        if ("AddressField".equals(componentType)){
//            return AddressField.class;
//        }
//        if ("CountrySelectField".equals(componentType)){
//            return CountrySelectField.class;
//        }
//        if ("LocationField".equals(componentType)){
//            return LocationField.class;
//        }
//        if ("CascadeSelectField".equals(componentType)){
//            return CascadeSelectField.class;
//        }
//
//
//        // 默认返回原类名
//        return Object.class;
//    }
    /**
     * 获取钉钉数据，并转换为实体对象
     * @param searchFormDatasResponseBody 钉钉数据查询参数对象
     * @param classes 实体对象class
     * @param <T> 实体类型
     * @return 转换后的实体对象列表
     */
    public static <T> List<T> getDingTalkAllData(SearchFormDatasResponseBody searchFormDatasResponseBody, Class<T> classes){
        if (searchFormDatasResponseBody==null) {
            return new ArrayList<>();
        }
        List<SearchFormDatasResponseBody.SearchFormDatasResponseBodyData> formData = searchFormDatasResponseBody.getData();
        Map<String, Field> dingNameWithFieldMap = getDingNameWithFieldMap(classes);
        List<T> test5s = new ArrayList<>();
        for (SearchFormDatasResponseBody.SearchFormDatasResponseBodyData bodyDatum : formData) {
            String instanceValue = bodyDatum.getInstanceValue();
            List<DingInstanceValueDto> list = JSONUtil.toList(instanceValue, DingInstanceValueDto.class);
            Map<String, Class<?>> subClassNameMap = getSubClassNameMap(classes);
            T t = setObjectFieldValue(list, dingNameWithFieldMap,subClassNameMap, classes);
            setDingBaseEntity(t,"formInstanceId",bodyDatum.getFormInstanceId());
            setDingBaseEntity(t,"dingCreatorUserId",bodyDatum.getCreatorUserId());
            setDingBaseEntity(t,"dingCreatedTime", DateUtil.parse(bodyDatum.getCreatedTimeGMT(),"yyyy-MM-dd'T'HH:mm'Z'"));
            setDingBaseEntity(t,"dingModifyUserId",bodyDatum.getModifierUserId());
            setDingBaseEntity(t,"dingModifyTime",DateUtil.parse(bodyDatum.getModifiedTimeGMT(),"yyyy-MM-dd'T'HH:mm'Z'"));

            test5s.add(t);
        }
        return test5s;
    }
    /**
     * 获取类下子类的小驼峰名称与类的映射
     * @param classes 目标类的Class对象
     * @param <T> 目标类型
     * @return 子类名称与Class对象的映射
     */
    private   static <T> Map<String, Class<?>> getSubClassNameMap(Class<T> classes){
        HashMap<String, Class<?>> stringClassHashMap = new HashMap<>();
        for (Class<?> aClass : classes.getClasses()) {
            String name = aClass.getName();
            String s = StrUtil.subAfter(name, "$", true);
            stringClassHashMap.put(StrUtil.lowerFirst(s),aClass);
        }
        return stringClassHashMap;
    }

    /**
     * 获取钉钉注解上的钉钉原始字段名与java字段名映射
     * @param classes 目标类的Class对象
     * @param <T> 目标类型
     * @return 钉钉字段名与Java Field对象的映射
     */
    private static<T> Map<String,Field> getDingNameWithFieldMap(Class<T> classes  ){
        Field[] declaredFields = classes.getDeclaredFields();
        HashMap<String, Field> dingNameWithFieldHashMap = new HashMap<>();
        for (Field declaredField : declaredFields) {
            DingFieldName annotation = declaredField.getAnnotation(DingFieldName.class);
            String value = annotation.value();
            declaredField.setAccessible(true);
            dingNameWithFieldHashMap.put(value,declaredField);
        }
        return dingNameWithFieldHashMap;
    }
    /**
     * 将表单Instance数据转换为实体类对象
     * @param list 钉钉实例数据列表
     * @param dingNameWithFieldMap 钉钉字段名与Java字段的映射
     * @param subClassNameMap 子类名称映射
     * @param classes 实体类Class对象
     * @param <T> 实体类型
     * @return 转换后的实体对象
     */
    @SneakyThrows
    public static <T> T setObjectFieldValue(List<DingInstanceValueDto> list, Map<String, Field> dingNameWithFieldMap, Map<String, Class<?>> subClassNameMap, Class<T> classes){
        T t = classes.newInstance();
        for (DingInstanceValueDto dingInstanceValueDto : list) {
            String fieldId = dingInstanceValueDto.getFieldId();
            String componentName = dingInstanceValueDto.getComponentName();
            Object fieldDataObject = dingInstanceValueDto.getFieldData();
            Field field = dingNameWithFieldMap.get(fieldId);
            if (field==null){
                continue;
            }
            if (((JSONObject) dingInstanceValueDto.getFieldData()).size()==0){
                continue;
            }
            Object fieldData2 = dingInstanceValueDto.getFieldData();
            Class<?> javaType = YidaUtil.getComponentClass(componentName);
            Object o;
            if (fieldData2 instanceof Collection){
                Collection fieldDataObject1 = (Collection) fieldDataObject;
                o = BeanUtil.copyToList(fieldDataObject1, javaType);
            }else {
                o = BeanUtil.copyProperties(fieldDataObject, javaType);
            }

            field.setAccessible(true);
            if (componentName.equals("TableField")){

                Map<String,Object> fieldDataOb = (Map) fieldDataObject;
                JSONArray o3 =(JSONArray) fieldDataOb.get("value");
                List<Object> objects = new ArrayList<>();
                String fieldName = field.getName();
                Class<?> aClass = subClassNameMap.get(fieldName);
                Map<String, Field> dingNameWithFieldMap1 = getDingNameWithFieldMap(aClass);
                for (Object object : o3) {
                    List<DingInstanceValueDto> dingInstanceValueDtos = JSONUtil.toList((JSONArray)object, DingInstanceValueDto.class);
                    Object o1 = setObjectFieldValue(dingInstanceValueDtos, dingNameWithFieldMap1,subClassNameMap, aClass);
                    objects.add(o1);
                }
                field.set(t,objects);
                continue;
            }
            field.set(t,o);


        }
        return t;
    }
    /**
     * 为对象的父类赋值
     * @param object
     * @param filedName
     * @param value
     * @param <T>
     */
    @SneakyThrows
    public static <T> void setDingBaseEntity(T object,String filedName,Object value){
        Class<?> aClass = object.getClass();
        Class<?> superclass = aClass.getSuperclass();
        Field field = superclass.getDeclaredField(filedName);
        field.setAccessible(true);
        field.set(object,value);
    }
    /**
     * 根据组件名获取组件类型名称
     *
     * @param componentName 组件名称
     * @return 组件类型名称，如果不存在则返回null
     */
    public static String getComponentType(String componentName) {
        if (componentName == null || componentName.isEmpty()) {
            return null;
        }
        return YidaConstantUtil.COMPONENT_TYPE_MAP.get(componentName);
    }

    /**
     * 根据组件名获取组件类型的Class对象
     *
     * @param componentName 组件名称
     * @return 组件类型的Class对象，如果不存在则返回null
     */
    public static Class<?> getComponentClass(String componentName) {
        if (componentName == null || componentName.isEmpty()) {
            return null;
        }
        return YidaConstantUtil.COMPONENT_CLASS_MAP.get(componentName);
    }

/**
     * 将表单数据转换为原始实体类对象
     * @param searchFormDatasResponseBody 搜索表单数据响应体
     * @param classes 实体类Class对象
     * @param <T> 实体类型
     * @return 转换后的原始实体对象列表
     */
    public static <T> List<T> transformDataToOriginalEntity(SearchFormDatasResponseBody searchFormDatasResponseBody,Class<T> classes){
        List<T> ts = yidaDataSyncService.transformDataToOriginalEntity(searchFormDatasResponseBody, classes);
        return ts;
    }
    /**
     * 将表单数据转换为简单实体类对象
     * @param searchFormDatasResponseBody 搜索表单数据响应体
     * @param classes 实体类Class对象
     * @param <T> 实体类型
     * @return 转换后的简单实体对象列表
     */
    public static <T> List<T> transformDataToSimpleEntity(SearchFormDatasResponseBody searchFormDatasResponseBody,Class<T> classes){
        List<T> ts = yidaDataSyncService.transformDataToSimpleEntity(searchFormDatasResponseBody, classes);
        return ts;
    }



    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        dingAccessTokenService=  applicationContext.getBean(DingAccessTokenService.class);
        clientService=  applicationContext.getBean(DingClientService.class);
       yidaDataSyncService= applicationContext.getBean(YidaDataSyncServiceImpl.class);
    }

}
