package top.mf.ding.uitl;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.MybatisSqlSessionFactoryBuilder;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;

import javax.sql.DataSource;

public class MybatisUtil {
    private static SqlSessionFactory sqlSessionFactory = null;

    public static <T> T getMapper(Class<T> classes) {
        SqlSession session = getSqlSession();
        T mapper = session.getMapper(classes);
        return mapper;
    }

    private static SqlSession getSqlSession() {
        if (sqlSessionFactory != null) {
            return sqlSessionFactory.openSession(true);
        }

        synchronized (MybatisUtil.class) {
            if (sqlSessionFactory != null) {
                return sqlSessionFactory.openSession(true);
            }
            DataSource dataSource = createSqliteDataSource();
            // 3) 基于 MyBatis-Plus 构建 SqlSessionFactory，并注册 Mapper 接口
            sqlSessionFactory = buildSqlSessionFactory(dataSource);
        }
        return sqlSessionFactory.openSession(true);
    }


    /**
     * 基于 MyBatis-Plus 构建 SqlSessionFactory，并注册需要使用的 Mapper 接口。
     *
     * @param dataSource 已创建好的数据源
     * @return SqlSessionFactory 实例
     */
    private static SqlSessionFactory buildSqlSessionFactory(DataSource dataSource) {
        // 使用 MyBatis-Plus 提供的配置类，等价于原生 MyBatis 的 Configuration
        MybatisConfiguration configuration = new MybatisConfiguration();
        // 注册 Mapper 接口，后续通过 session.getMapper(UserMapper.class) 获取代理实现
        configuration.addMappers("top.mf.ding.mapper");
        // 组装运行环境：事务工厂 + 数据源
        Environment environment = new Environment("dev", new JdbcTransactionFactory(), dataSource);
        configuration.setEnvironment(environment);
        // 通过 MyBatis-Plus 的构建器生成 SqlSessionFactory
        return new MybatisSqlSessionFactoryBuilder().build(configuration);
    }

    /**
     * 创建 SQLite 数据库的数据源（使用 HikariCP 连接池）。
     * 这里的所有配置均写在代码中，满足"数据源配置写到代码里"的要求。
     */
    private static DataSource createSqliteDataSource() {
        HikariConfig config = new HikariConfig();
        // SQLite 数据库文件路径
        config.setJdbcUrl("jdbc:sqlite:./mf-db/database.db");
        // SQLite 不需要用户名和密码
        config.setDriverClassName("org.sqlite.JDBC");
        config.setMaximumPoolSize(5);
        // SQLite 特定配置：避免连接池相关的一些问题
        config.setConnectionTestQuery("SELECT 1");
        config.setMaxLifetime(60000); // 60秒
        config.setIdleTimeout(45000);  // 45秒
        return new HikariDataSource(config);
    }


}
