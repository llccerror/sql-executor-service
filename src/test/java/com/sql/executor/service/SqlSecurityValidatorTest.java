package com.sql.executor.service;

import com.sql.executor.config.SqlExecutorProperties;
import com.sql.executor.exception.SqlSecurityException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SqlSecurityValidatorTest {

    @Autowired
    private SqlSecurityValidator securityValidator;

    @Autowired
    private SqlExecutorProperties properties;

    @Test
    void testValidSelect() {
        String sql = "SELECT * FROM users WHERE id = 1";
        assertDoesNotThrow(() -> securityValidator.validate(sql));
    }

    @Test
    void testValidInsert() {
        String sql = "INSERT INTO users (id, name) VALUES (1, 'Alice')";
        assertDoesNotThrow(() -> securityValidator.validate(sql));
    }

    @Test
    void testValidCreateTable() {
        String sql = "CREATE TABLE users (id INT PRIMARY KEY, name VARCHAR(100))";
        assertDoesNotThrow(() -> securityValidator.validate(sql));
    }

    @Test
    void testValidDropTable() {
        String sql = "DROP TABLE IF EXISTS users";
        assertDoesNotThrow(() -> securityValidator.validate(sql));
    }

    @Test
    void testValidAggregateFunction() {
        String sql = "SELECT COUNT(*), AVG(age) FROM users";
        assertDoesNotThrow(() -> securityValidator.validate(sql));
    }

    @Test
    void testValidStringFunction() {
        String sql = "SELECT UPPER(name), LENGTH(name) FROM users";
        assertDoesNotThrow(() -> securityValidator.validate(sql));
    }

    @Test
    void testValidDateFunction() {
        String sql = "SELECT CURRENT_DATE, NOW()";
        assertDoesNotThrow(() -> securityValidator.validate(sql));
    }

    @Test
    void testSqlInjectionUnionSelect() {
        String sql = "SELECT * FROM users WHERE id = 1 UNION SELECT * FROM admin";
        SqlSecurityException exception = assertThrows(
            SqlSecurityException.class,
            () -> securityValidator.validate(sql)
        );
        assertEquals("FUNCTION_NOT_IN_WHITELIST", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("not in the allowed function whitelist"));
    }


    @Test
    void testDangerousKeywordDropDatabase() {
        String sql = "DROP DATABASE testdb";
        SqlSecurityException exception = assertThrows(
            SqlSecurityException.class,
            () -> securityValidator.validate(sql)
        );
        assertTrue(exception.getMessage().contains("Dangerous keyword"));
    }

    @Test
    void testDangerousKeywordTruncate() {
        String sql = "TRUNCATE TABLE users";
        SqlSecurityException exception = assertThrows(
            SqlSecurityException.class,
            () -> securityValidator.validate(sql)
        );
        assertTrue(exception.getMessage().contains("Dangerous keyword"));
    }

    @Test
    void testDangerousFunctionPgSleep() {
        String sql = "SELECT pg_sleep(10)";
        SqlSecurityException exception = assertThrows(
            SqlSecurityException.class,
            () -> securityValidator.validate(sql)
        );
        assertEquals("DANGEROUS_FUNCTION", exception.getErrorCode());
        assertTrue(exception.getMessage().contains("Dangerous function"));
    }

    @Test
    void testFunctionNotInWhitelist() {
        String sql = "SELECT some_unknown_function() FROM users";
        SqlSecurityException exception = assertThrows(
            SqlSecurityException.class,
            () -> securityValidator.validate(sql)
        );
        assertTrue(exception.getMessage().contains("not in the allowed function whitelist"));
    }

    @Test
    void testScriptLengthExceeded() {
        StringBuilder longSql = new StringBuilder("SELECT * FROM users WHERE id IN (");
        for (int i = 0; i < 10000; i++) {
            longSql.append(i).append(",");
        }
        longSql.append("99999)");

        SqlSecurityException exception = assertThrows(
            SqlSecurityException.class,
            () -> securityValidator.validate(longSql.toString())
        );
        assertTrue(exception.getMessage().contains("exceeds maximum allowed length"));
    }

    @Test
    void testEmptyScript() {
        String sql = "";
        SqlSecurityException exception = assertThrows(
            SqlSecurityException.class,
            () -> securityValidator.validate(sql)
        );
        assertTrue(exception.getMessage().contains("cannot be empty"));
    }

    @Test
    void testNullScript() {
        SqlSecurityException exception = assertThrows(
            SqlSecurityException.class,
            () -> securityValidator.validate(null)
        );
        assertTrue(exception.getMessage().contains("cannot be empty"));
    }

    @Test
    void testValidMultipleStatements() {
        String sql = "DROP TABLE IF EXISTS test; " +
            "CREATE TABLE test (id INT); " +
            "INSERT INTO test VALUES (1); " +
            "SELECT * FROM test;";
        assertDoesNotThrow(() -> securityValidator.validate(sql));
    }

    @Test
    void testValidJsonFunction() {
        String sql = "SELECT JSON_BUILD_OBJECT('name', 'Alice') as json_data";
        assertDoesNotThrow(() -> securityValidator.validate(sql));
    }
}