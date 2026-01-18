package com.sql.executor.parser;

import com.sql.executor.exception.SqlExecutionException;
import net.sf.jsqlparser.statement.Statement;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class JSQLParserHelperTest {

    @Test
    void testParseStatementsWithSemicolonInString() {
        String sql = "INSERT INTO t VALUES ('test;value'); DROP TABLE users;";
        assertDoesNotThrow(() -> {
            List<Statement> statements = JSQLParserHelper.parseStatements(sql);
            assertEquals(2, statements.size());
        });
    }

    @Test
    void testParseStatementsEmpty() {
        String sql = "";
        assertThrows(SqlExecutionException.class, () -> JSQLParserHelper.parseStatements(sql));
    }

    @Test
    void testParseStatementsNull() {
        String sql = null;
        assertThrows(SqlExecutionException.class, () -> JSQLParserHelper.parseStatements(sql));
    }

    @Test
    void testGetStatementType() {
        assertDoesNotThrow(() -> {
            Statement selectStmt = JSQLParserHelper.parseSingleStatement("SELECT * FROM users");
            assertEquals("SELECT", JSQLParserHelper.getStatementType(selectStmt));

            Statement insertStmt = JSQLParserHelper.parseSingleStatement("INSERT INTO users VALUES (1, 'test')");
            assertEquals("INSERT", JSQLParserHelper.getStatementType(insertStmt));

            Statement updateStmt = JSQLParserHelper.parseSingleStatement("UPDATE users SET name = 'test'");
            assertEquals("UPDATE", JSQLParserHelper.getStatementType(updateStmt));

            Statement deleteStmt = JSQLParserHelper.parseSingleStatement("DELETE FROM users WHERE id = 1");
            assertEquals("DELETE", JSQLParserHelper.getStatementType(deleteStmt));
        });
    }

    @Test
    void testIsSelectStatement() {
        assertDoesNotThrow(() -> {
            Statement selectStmt = JSQLParserHelper.parseSingleStatement("SELECT * FROM users");
            assertTrue(JSQLParserHelper.isSelectStatement(selectStmt));

            Statement insertStmt = JSQLParserHelper.parseSingleStatement("INSERT INTO users VALUES (1, 'test')");
            assertFalse(JSQLParserHelper.isSelectStatement(insertStmt));
        });
    }

    @Test
    void testExtractNestedFunctions() {
        assertDoesNotThrow(() -> {
            String sql = "SELECT UPPER(TRIM(name)) FROM users";
            java.util.Set<String> functions = FunctionExtractor.extractFunctions(sql);
            assertTrue(functions.contains("UPPER"));
            assertTrue(functions.contains("TRIM"));
        });
    }

    @Test
    void testExtractAggregateFunctions() {
        assertDoesNotThrow(() -> {
            String sql = "SELECT COUNT(*), AVG(age), MAX(age) FROM users";
            java.util.Set<String> functions = FunctionExtractor.extractFunctions(sql);
            assertTrue(functions.contains("COUNT"));
            assertTrue(functions.contains("AVG"));
            assertTrue(functions.contains("MAX"));
        });
    }
}
