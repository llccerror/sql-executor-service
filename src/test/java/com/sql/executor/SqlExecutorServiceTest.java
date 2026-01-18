package com.sql.executor;

import com.sql.executor.dto.SqlExecutionRequest;
import com.sql.executor.dto.SqlExecutionResponse;
import com.sql.executor.service.SqlExecutionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.yml")
class SqlExecutorServiceTest {

    @Autowired
    private SqlExecutionService sqlExecutionService;

    @Test
    void testCreateTableAndSelect() {
        String sqlScript = "DROP TABLE IF EXISTS test_users; " +
            "CREATE TABLE test_users (" +
            "id INT PRIMARY KEY, " +
            "name VARCHAR(100), " +
            "age INT" +
            "); " +
            "INSERT INTO test_users VALUES (1, 'Alice', 25); " +
            "INSERT INTO test_users VALUES (2, 'Bob', 30); " +
            "SELECT * FROM test_users WHERE age > 20;";

        SqlExecutionResponse response = sqlExecutionService.executeSqlScript(sqlScript);

        assertTrue(response.isSuccess());
        assertNotNull(response.getQueryResult());
        assertEquals(2, response.getQueryResult().getRowCount());
        assertEquals(2, response.getAffectedRows());
    }

    @Test
    void testInsertOnly() {
        String sqlScript = "INSERT INTO test_users VALUES (3, 'Charlie', 35); " +
            "UPDATE test_users SET age = age + 1 WHERE id = 1;";

        SqlExecutionResponse response = sqlExecutionService.executeSqlScript(sqlScript);

        assertTrue(response.isSuccess());
        assertNull(response.getQueryResult());
        assertEquals(3, response.getAffectedRows());
    }

    @Test
    void testAggregateFunctions() {
        String sqlScript = "SELECT COUNT(*) as total, AVG(age) as avg_age, MAX(age) as max_age FROM test_users;";

        SqlExecutionResponse response = sqlExecutionService.executeSqlScript(sqlScript);

        assertTrue(response.isSuccess());
        assertNotNull(response.getQueryResult());
        assertEquals(1, response.getQueryResult().getRowCount());
        assertEquals(3, response.getQueryResult().getColumns().size());
    }

    @Test
    void testStringFunctions() {
        String sqlScript = "SELECT UPPER(name) as upper_name, LENGTH(name) as name_length FROM test_users;";

        SqlExecutionResponse response = sqlExecutionService.executeSqlScript(sqlScript);

        assertTrue(response.isSuccess());
        assertNotNull(response.getQueryResult());
        assertTrue(response.getQueryResult().getRowCount() > 0);
    }

    @Test
    void testDateFunctions() {
        String sqlScript = "SELECT CURRENT_DATE as today, NOW() as current_time;";

        SqlExecutionResponse response = sqlExecutionService.executeSqlScript(sqlScript);

        assertTrue(response.isSuccess());
        assertNotNull(response.getQueryResult());
        assertEquals(1, response.getQueryResult().getRowCount());
    }

    @Test
    void testNestedFunctions() {
        String sqlScript = "SELECT UPPER(TRIM(name)) FROM test_users;";
        SqlExecutionResponse response = sqlExecutionService.executeSqlScript(sqlScript);
        assertTrue(response.isSuccess());
    }

    @Test
    void testComplexQueryWithJoins() {
        String sqlScript = "CREATE TABLE test_departments (id INT, name VARCHAR(100)); " +
            "INSERT INTO test_departments VALUES (1, 'IT'), (2, 'HR'); " +
            "SELECT u.id, u.name, d.name as dept FROM test_users u CROSS JOIN test_departments d;";

        SqlExecutionResponse response = sqlExecutionService.executeSqlScript(sqlScript);
        assertTrue(response.isSuccess());
    }

    @Test
    void testParameterizedStringLiterals() {
        String sqlScript = "INSERT INTO test_users VALUES (4, 'Test User', 40); SELECT * FROM test_users WHERE id = 4;";
        SqlExecutionResponse response = sqlExecutionService.executeSqlScript(sqlScript);
        assertTrue(response.isSuccess());
        assertEquals(1, response.getQueryResult().getRowCount());
    }
}
