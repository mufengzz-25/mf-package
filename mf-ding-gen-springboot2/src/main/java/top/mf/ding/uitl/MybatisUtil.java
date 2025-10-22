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
            DataSource dataSource = createH2DataSource();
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
     * 创建 H2 内存数据库的数据源（使用 HikariCP 连接池）。
     * 这里的所有配置均写在代码中，满足“数据源配置写到代码里”的要求。
     */
    private static DataSource createH2DataSource() {
        HikariConfig config = new HikariConfig();
        // MODE=MySQL 让 H2 在 SQL 语法上更接近 MySQL；DB_CLOSE_DELAY=-1 保持内存库会话期间不关闭
        // DATABASE_TO_UPPER=false 避免自动转大写，便于与实体/表名映射
        config.setJdbcUrl("jdbc:mysql://localhost:3306/gen_test?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8&autoReconnect=true&rewriteBatchedStatements=true&allowPublicKeyRetrieval=true&nullCatalogMeansCurrent=true");
        config.setUsername("root");
        config.setPassword("root");
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");
        config.setMaximumPoolSize(5);
        return new HikariDataSource(config);
    }


}
