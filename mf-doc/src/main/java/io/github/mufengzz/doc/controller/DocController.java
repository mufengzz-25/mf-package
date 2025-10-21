package io.github.mufengzz.doc.controller;

import io.github.mufengzz.doc.config.properties.SpringDocProperties;
import lombok.Data;


import org.springdoc.core.SpringDocConfigProperties;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Set;

/**
 * 接口文档收集
 */
@RestController
@RequestMapping("/v3/api-docs")
public class DocController {
    @Resource
    SpringDocProperties springDocConfigProperties;
    
    // 配置用户名和密码（建议将这些配置移到配置文件中）
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";
    private static final String REALM = "Swagger Documentation";

    /**
     * 收集接口
     * @param request
     * @param response
     * @return
     */
//@SaIgnore
    @GetMapping("/swagger-config")
    public Root gettest(HttpServletRequest request, HttpServletResponse response){
        
        // 获取 Authorization 头
        String authHeader = request.getHeader("Authorization");
        
        // 如果没有认证信息或认证失败，返回 401 并要求认证
        if (!isAuthorized(authHeader)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setHeader("WWW-Authenticate", "Basic realm=\"" + REALM + "\"");
            return null;
        }

        Root root = new Root();
        root.setConfigUrl("/v3/api-docs/swagger-config");
        root.setOauth2RedirectUrl("http://localhost:9095/swagger-ui/oauth2-redirect.html");
        List<SpringDocConfigProperties.GroupConfig> groupConfigs = springDocConfigProperties.getGroupConfigs();
        ArrayList<Urls> urlsArrayList = new ArrayList<>();
        for (SpringDocConfigProperties.GroupConfig groupConfig : groupConfigs) {
            // 过滤掉默认分组（group 为 null 或空字符串或 "default"）
            // SpringDoc 自动创建的默认分组通常没有 group 名称或名称为 "default"
            String groupName = groupConfig.getGroup();
            if (groupName == null || groupName.trim().isEmpty() || "default".equalsIgnoreCase(groupName)) {
                continue; // 跳过默认分组
            }
            
            Urls urls = new Urls();
            urls.setUrl("/v3/api-docs/"+groupConfig.getGroup());
            urls.setName(groupConfig.getGroup());
            urlsArrayList.add(urls);
        }
        root.setUrls(urlsArrayList);
        root.setValidatorUrl("");
        return root;

    }
    
    /**
     * 验证 Basic 认证
     * @param authHeader Authorization 头的值
     * @return 是否认证成功
     */
    private boolean isAuthorized(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Basic ")) {
            return false;
        }
        
        try {
            // 解码 Base64 编码的认证信息
            String base64Credentials = authHeader.substring("Basic ".length());
            byte[] decodedBytes = Base64.getDecoder().decode(base64Credentials);
            String credentials = new String(decodedBytes, StandardCharsets.UTF_8);
            
            // credentials 格式为 "username:password"
            String[] parts = credentials.split(":", 2);
            if (parts.length != 2) {
                return false;
            }
            
            String username = parts[0];
            String password = parts[1];
            
            // 验证用户名和密码
            return USERNAME.equals(username) && PASSWORD.equals(password);
        } catch (Exception e) {
            return false;
        }
    }

@Data
    public static class Root{
        private String configUrl;
        private String oauth2RedirectUrl;
        private List<Urls> urls;
        private String validatorUrl;
    }
    @Data
    public static class Urls{
        private String url;
        private String name;
    }

}
