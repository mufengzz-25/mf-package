package top.mf.generator.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;

import java.sql.Connection;
import java.util.Properties;

/**
 * MyBatis 拦截器：在每次数据库查询/更新前打印 SQL
 */
@Slf4j
@Intercepts({
    @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class SqlLoggingInterceptor implements Interceptor {

    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        try {
            StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
            MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
            Object boundSql = metaObject.getValue("delegate.boundSql");
            if (boundSql != null) {
                String sql = (String) SystemMetaObject.forObject(boundSql).getValue("sql");
                Object parameterObject = SystemMetaObject.forObject(boundSql).getValue("parameterObject");
                log.info("SQL ==> {} | params: {}", sql, parameterObject);
            }
        } catch (Exception e) {
            log.warn("SQL 日志拦截失败: {}", e.getMessage());
        }
        return invocation.proceed();
    }

    @Override
    public Object plugin(Object target) {
        return Plugin.wrap(target, this);
    }

    @Override
    public void setProperties(Properties properties) {
        // no-op
    }
}


