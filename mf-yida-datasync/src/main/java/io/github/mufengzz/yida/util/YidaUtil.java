package io.github.mufengzz.yida.util;

import com.aliyun.dingtalkyida_1_0.models.SearchFormDatasRequest;

public class YidaUtil {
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

}
