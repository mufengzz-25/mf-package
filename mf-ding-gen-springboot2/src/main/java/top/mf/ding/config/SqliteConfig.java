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
            

                // 初始化数据库表结构
                initDatabase(connection);
                log.info("数据库初始化完成");

            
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
            // 检查并创建 mf_ding_table 表
            if (!tableExists(connection, "mf_ding_table")) {
                log.info("表 mf_ding_table 不存在，开始创建...");
                String createDingTableSql = "CREATE TABLE mf_ding_table (\n" +
                    "  id INTEGER NOT NULL PRIMARY KEY,\n" +
                    "  table_name TEXT,\n" +
                    "  app_key TEXT,\n" +
                    "  app_secret TEXT,\n" +
                    "  app_type TEXT,\n" +
                    "  system_token TEXT,\n" +
                    "  formId TEXT,\n" +
                    "  create_time TEXT,\n" +
                    "  update_time TEXT,\n" +
                    "  class_name TEXT\n" +
                    ");";
                statement.executeUpdate(createDingTableSql);
                log.info("表 mf_ding_table 创建成功");
            } else {
                log.info("表 mf_ding_table 已存在，跳过创建");
            }
            
            // 检查并创建 mf_ding_column 表
            if (!tableExists(connection, "mf_ding_column")) {
                log.info("表 mf_ding_column 不存在，开始创建...");
                String createDingColumnSql = "CREATE TABLE mf_ding_column (\n" +
                    "  id INTEGER NOT NULL PRIMARY KEY,\n" +
                    "  component_ch TEXT,\n" +
                    "  component_field_id BLOB,\n" +
                    "  java_field_name TEXT,\n" +
                    "  table_id INTEGER,\n" +
                    "  parent_id INTEGER,\n" +
                    "  create_time TEXT,\n" +
                    "  update_time TEXT,\n" +
                    "  has_select INTEGER DEFAULT 1,\n" +
                    "  origin_type TEXT,\n" +
                    "  simple_type TEXT\n" +
                    ");";
                statement.executeUpdate(createDingColumnSql);
                log.info("表 mf_ding_column 创建成功");
            } else {
                log.info("表 mf_ding_column 已存在，跳过创建");
            }
            
            // 如果配置了额外的初始化SQL，执行它
            if (initSql != null && !initSql.trim().isEmpty()) {
                statement.executeUpdate(initSql);
                log.info("执行自定义初始化SQL完成");
            }
            
            log.info("数据库表结构初始化完成");
        }
    }
    
    /**
     * 检查表是否存在
     */
    private boolean tableExists(Connection connection, String tableName) throws Exception {
        String query = "SELECT name FROM sqlite_master WHERE type='table' AND name='" + tableName + "';";
        try (Statement statement = connection.createStatement();
             java.sql.ResultSet resultSet = statement.executeQuery(query)) {
            return resultSet.next();
        }
    }
}

