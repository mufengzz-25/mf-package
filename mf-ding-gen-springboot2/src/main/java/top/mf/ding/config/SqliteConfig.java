package top.mf.ding.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * SQLite数据库初始化配置
 * 在系统启动时检查并创建数据库
 */
@Slf4j
@Configuration
@Order(1)  // 确保在其他组件之前执行
public class SqliteConfig implements CommandLineRunner {


    private String dbPath="./mf-db/database.db";

    @Value("${sqlite.db.init-sql:}")
    private String initSql;

    @Override
    public void run(String... args) throws Exception {
        log.info("开始检查SQLite数据库...");
        
        // 解析数据库路径
        Path fullDbPath = Paths.get(dbPath);
        File dbFile = fullDbPath.toFile();
        
        // 检查数据库文件是否存在
        boolean needInit = !dbFile.exists();
        
        if (needInit) {
            log.info("数据库文件不存在，准备创建: {}", fullDbPath.toAbsolutePath());
            
            // 确保父目录存在
            File parentDir = dbFile.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (created) {
                    log.info("成功创建数据库目录: {}", parentDir.getAbsolutePath());
                } else {
                    log.warn("数据库目录可能已存在或创建失败: {}", parentDir.getAbsolutePath());
                }
            }
        } else {
            log.info("数据库文件已存在: {}", fullDbPath.toAbsolutePath());
        }
        
        // 建立数据库连接（如果文件不存在，SQLite会自动创建）
        String jdbcUrl = "jdbc:sqlite:" + dbPath;
        try (Connection connection = DriverManager.getConnection(jdbcUrl)) {
            log.info("成功连接到SQLite数据库: {}", jdbcUrl);
            
            if (needInit) {
                // 初始化数据库表结构
                initDatabase(connection);
                log.info("数据库初始化完成");
            }
            
            // 验证数据库连接
            if (connection.isValid(5)) {
                log.info("SQLite数据库状态正常");
            }
        } catch (Exception e) {
            log.error("SQLite数据库初始化失败", e);
            throw e;
        }
    }

    /**
     * 初始化数据库表结构
     */
    private void initDatabase(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement()) {
            // 创建示例表（可根据实际需求修改）
            String createTableSql = "CREATE TABLE IF NOT EXISTS sys_config (\n" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                "    config_key VARCHAR(100) NOT NULL UNIQUE,\n" +
                "    config_value TEXT,\n" +
                "    config_type VARCHAR(50),\n" +
                "    description VARCHAR(500),\n" +
                "    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,\n" +
                "    update_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ");\n" +
                "\n" +
                "CREATE TABLE IF NOT EXISTS sys_log (\n" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT,\n" +
                "    log_type VARCHAR(50),\n" +
                "    log_content TEXT,\n" +
                "    log_level VARCHAR(20),\n" +
                "    create_time DATETIME DEFAULT CURRENT_TIMESTAMP\n" +
                ");";
            
            // 执行建表语句
            statement.executeUpdate(createTableSql);
            log.info("数据库表结构创建成功");
            
            // 如果配置了额外的初始化SQL，执行它
            if (initSql != null && !initSql.trim().isEmpty()) {
                statement.executeUpdate(initSql);
                log.info("执行自定义初始化SQL完成");
            }
            
            // 插入初始数据
            String insertInitDataSql = "INSERT OR IGNORE INTO sys_config (config_key, config_value, config_type, description)\n" +
                "VALUES ('db_version', '1.0.0', 'system', '数据库版本号');\n" +
                "\n" +
                "INSERT OR IGNORE INTO sys_log (log_type, log_content, log_level)\n" +
                "VALUES ('SYSTEM', '数据库初始化完成', 'INFO');";
            
            statement.executeUpdate(insertInitDataSql);
            log.info("初始数据插入成功");
        }
    }
}

