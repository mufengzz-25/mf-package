package top.mf.generator.config;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
@ComponentScan("top.mf.generator")
@MapperScan("top.mf.generator.mapper")
public class InitConfig {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 项目启动完成后执行初始化检查
     */
    @PostConstruct
    public void initGeneratorTables() {
        log.info("开始检查代码生成器相关表是否存在...");

        // 需要检查的表名列表
        List<String> requiredTables = Arrays.asList(
            "mf_gen_table",
            "mf_gen_table_column",
            "mf_gen_template"
        );

        try {
            // 检查表是否存在
            boolean allTablesExist = true;
            for (String tableName : requiredTables) {
                if (!isTableExists(tableName)) {
                    log.warn("表 {} 不存在", tableName);
                    allTablesExist = false;
                }
            }

            // 如果有表不存在，执行初始化SQL
            if (!allTablesExist) {
                log.info("检测到代码生成器表缺失，开始执行初始化SQL...");
                executeInitSql();
                log.info("代码生成器表初始化完成");
            } else {
                log.info("代码生成器相关表已存在，跳过初始化");
            }

        } catch (Exception e) {
            log.error("初始化代码生成器表时发生错误", e);
        }
    }

    /**
     * 检查表是否存在
     * @param tableName 表名
     * @return 是否存在
     */
    private boolean isTableExists(String tableName) {
        try {
            String sql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, tableName);
            return count != null && count > 0;
        } catch (Exception e) {
            log.error("检查表 {} 是否存在时发生错误: {}", tableName, e.getMessage());
            return false;
        }
    }

    /**
     * 执行初始化SQL脚本
     */
    private void executeInitSql() throws IOException {
        ClassPathResource resource = new ClassPathResource("sql/init.sql");
        if (!resource.exists()) {
            log.error("初始化SQL文件不存在: sql/init.sql");
            return;
        }

        // 读取SQL文件内容
        byte[] sqlBytes = FileCopyUtils.copyToByteArray(resource.getInputStream());
        String sqlContent = new String(sqlBytes, StandardCharsets.UTF_8);

        // 按分号分割SQL语句
        String[] sqlStatements = sqlContent.split(";");

        for (String sql : sqlStatements) {
            sql = sql.trim();
            if (!sql.isEmpty() && !sql.startsWith("--")) {
                try {
                    jdbcTemplate.execute(sql);
                    log.debug("执行SQL成功: {}", sql.substring(0, Math.min(sql.length(), 50)) + "...");
                } catch (Exception e) {
                    log.error("执行SQL失败: {}, 错误: {}", sql.substring(0, Math.min(sql.length(), 50)) + "...", e.getMessage());
                }
            }
        }
    }
}
