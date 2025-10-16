package top.mf.ding.service;

import javax.servlet.http.HttpServletResponse;

public interface DingTemplateExcelService {
    void headerExcelAndChildrenAndTableName(Long tableId);
    /**
     * s生成java类
     * @param tableId
     */
    public void genJava(Long tableId, HttpServletResponse response);
}
