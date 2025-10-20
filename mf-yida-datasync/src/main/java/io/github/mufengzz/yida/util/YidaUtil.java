package io.github.mufengzz.yida.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasHeaders;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasRequest;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasResponse;
import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasResponseBody;
import com.aliyun.teautil.models.RuntimeOptions;
import io.github.mufengzz.yida.annotation.DingFieldName;
import io.github.mufengzz.yida.entity.DingPage;
import io.github.mufengzz.yida.properties.DingProperties;
import io.github.mufengzz.yida.service.DingAccessTokenService;
import io.github.mufengzz.yida.service.DingClientService;
import io.github.mufengzz.yida.service.impl.YidaDataSyncServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;

@Component
@Slf4j
public class YidaUtil implements ApplicationContextAware {

//    private static DingClientService clientService=SpringUtil.getBean("dingClientService");
//    private static DingAccessTokenService dingAccessTokenService= SpringUtil.getBean("dingAccessTokenService");
    private static DingClientService clientService;
    private static DingAccessTokenService dingAccessTokenService;
    private static YidaDataSyncServiceImpl yidaDataSyncService;
    private static DingProperties dingProperties;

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
     * @param searchFormDatasRequest 查询表单数据的请求对象
     * @return 返回查询结果的响应对象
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
        } catch (Exception _err) {
        log.error("表单号：{}，查询数据失败"+_err.getMessage(), searchFormDatasRequest.formUuid);
            throw new RuntimeException(_err);
        }
        return data;
    }
    /**
     * 快速查询一条钉钉表单数据，主要用以获取数据总数，便于分页。按创建时间顺序查询
     * @param appToken 应用标识
     * @param systemToken 系统标识
     * @param formId 表单ID
     * @param modifiedFrom 钉钉数据更新最小时间
     * @return 钉钉表单数据查询结果
     */
    public static SearchFormDatasResponseBody quickQueryTableSingle(String appToken, String systemToken, String formId,Date modifiedFrom) {
        if (StrUtil.isBlank(dingProperties.getDingUserId())){
            throw new RuntimeException("请配置用以查询的钉钉用户ID");
        }
        SearchFormDatasRequest searchFormDatasRequest = new SearchFormDatasRequest();
        searchFormDatasRequest.setAppType(appToken);
        searchFormDatasRequest.setSystemToken(systemToken);
        searchFormDatasRequest.setUserId(dingProperties.getDingUserId());
        searchFormDatasRequest.setLanguage("zh_CN");
        searchFormDatasRequest.setFormUuid(formId);
        searchFormDatasRequest.setCurrentPage(1);
        searchFormDatasRequest.setPageSize(1);
        searchFormDatasRequest.setDynamicOrder("{\"gmt_create\":\"+\"}");
        searchFormDatasRequest.setModifiedFromTimeGMT(DateUtil.format(modifiedFrom, "yyyy-MM-dd'T'HH:mm'Z'"));
        SearchFormDatasResponseBody searchFormDatasResponseBody = queryTableData(searchFormDatasRequest);
        return searchFormDatasResponseBody;
    }

    /**
     * 快速创建查询表单数据请求
     * @param appToken 应用令牌
     * @param systemToken 系统令牌
     * @param formId 表单ID
     * @param modifiedFrom 修改时间起始点
     * @return 返回查询请求对象
     */
    public static SearchFormDatasRequest quickCreateBaseRequest(String appToken, String systemToken, String formId,Date modifiedFrom) {
        if (StrUtil.isBlank(dingProperties.getDingUserId())){
            throw new RuntimeException("请配置用以查询的钉钉用户ID");
        }
        SearchFormDatasRequest searchFormDatasRequest = new SearchFormDatasRequest();
        searchFormDatasRequest.setAppType(appToken);
        searchFormDatasRequest.setSystemToken(systemToken);
        searchFormDatasRequest.setUserId(dingProperties.getDingUserId());
        searchFormDatasRequest.setLanguage("zh_CN");
        searchFormDatasRequest.setFormUuid(formId);
        searchFormDatasRequest.setDynamicOrder("{\"gmt_create\":\"+\"}");
        if (modifiedFrom!=null){
            searchFormDatasRequest.setModifiedFromTimeGMT(DateUtil.format(modifiedFrom, "yyyy-MM-dd'T'HH:mm'Z'"));
        }
        return searchFormDatasRequest;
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
     * 为对象的父类赋值
     * @param object 目标对象
     * @param filedName 字段名称
     * @param value 要设置的值
     * @param <T> 对象类型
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

    /**
     * 自动分页循环查询数据，并将数据传递给消费者进行处理
     * @param appToken 应用令牌
     * @param systemToken 系统令牌
     * @param formId 表单ID
     * @param startModifyTime 开始修改时间
     * @param classes 目标类型
     * @param consumer 数据消费者
     * @param <T> 数据类型
     */
    public <T> void queryPageData(String appToken, String systemToken, String formId,Date startModifyTime, Class<T> classes,
                                       Consumer<DingPage<T>> consumer) {

        SearchFormDatasRequest searchFormDatasRequest = dingStandardRequest(appToken, systemToken, formId);
        SearchFormDatasResponseBody searchFormDatasResponseBody = YidaUtil.quickQueryTableSingle(appToken, systemToken, formId, startModifyTime);
        Integer totalCount = searchFormDatasResponseBody.getTotalCount().intValue();
        int pageSize = 100;
        int l = (int) (totalCount / pageSize);
        if (totalCount % pageSize > 0) {
            l++;
        }

        for (int i = 1; i <= l; i++) {
            searchFormDatasRequest.setCurrentPage(i);
            searchFormDatasRequest.setPageSize(pageSize);
            SearchFormDatasResponseBody searchFormDatasResponseBody2 = YidaUtil.queryTableData(searchFormDatasRequest);

            List<T> dingTalkAllData = YidaUtil.transformDataToSimpleEntity(searchFormDatasResponseBody2, classes);
            DingPage<T> dingPage = new DingPage<>(totalCount, pageSize, searchFormDatasResponseBody2.currentPage.intValue(), dingTalkAllData);
            consumer.accept(dingPage);
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        dingAccessTokenService=  applicationContext.getBean(DingAccessTokenService.class);
        clientService=  applicationContext.getBean(DingClientService.class);
       yidaDataSyncService= applicationContext.getBean(YidaDataSyncServiceImpl.class);
       dingProperties= applicationContext.getBean(DingProperties.class);
    }

}
