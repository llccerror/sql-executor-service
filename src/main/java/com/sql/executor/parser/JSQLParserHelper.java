package com.sql.executor.parser;

import com.sql.executor.exception.SqlExecutionException;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.delete.Delete;
import net.sf.jsqlparser.statement.insert.Insert;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.update.Update;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class JSQLParserHelper {

    private static final Logger logger = LoggerFactory.getLogger(JSQLParserHelper.class);

    public static List<Statement> parseStatements(String sqlScript) {
        if (sqlScript == null || sqlScript.trim().isEmpty()) {
            throw new SqlExecutionException("SQL script cannot be empty");
        }

        try {
            String cleanedScript = removeComments(sqlScript);
            List<Statement> statements = new ArrayList<>();
            
            String[] statementStrings = cleanedScript.split(";\\s*(?=([^']*'[^']*')*[^']*$)");
            
            for (String stmtStr : statementStrings) {
                String trimmed = stmtStr.trim();
                if (!trimmed.isEmpty()) {
                    try {
                        Statement stmt = CCJSqlParserUtil.parse(trimmed);
                        statements.add(stmt);
                    } catch (JSQLParserException e) {
                        logger.warn("Failed to parse statement: {}", trimmed);
                        throw new SqlExecutionException("Failed to parse SQL statement: " + e.getMessage(), e);
                    }
                }
            }

            if (statements.isEmpty()) {
                throw new SqlExecutionException("No valid SQL statements found in script");
            }

            logger.debug("Parsed {} SQL statements from script", statements.size());
            return statements;
            
        } catch (Exception e) {
            throw new SqlExecutionException("Failed to parse SQL script: " + e.getMessage(), e);
        }
    }

    public static Statement parseSingleStatement(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            throw new SqlExecutionException("SQL statement cannot be empty");
        }

        try {
            return CCJSqlParserUtil.parse(sql);
        } catch (JSQLParserException e) {
            throw new SqlExecutionException("Failed to parse SQL statement: " + e.getMessage(), e);
        }
    }

    public static String getStatementType(Statement stmt) {
        if (stmt instanceof Select) {
            return "SELECT";
        } else if (stmt instanceof Insert) {
            return "INSERT";
        } else if (stmt instanceof Update) {
            return "UPDATE";
        } else if (stmt instanceof Delete) {
            return "DELETE";
        } else {
            String upperStmt = stmt.toString().toUpperCase();
            if (upperStmt.startsWith("CREATE TABLE")) {
                return "CREATE TABLE";
            } else if (upperStmt.startsWith("DROP TABLE IF EXISTS")) {
                return "DROP TABLE IF EXISTS";
            } else if (upperStmt.startsWith("DROP TABLE")) {
                return "DROP TABLE";
            }
            return "UNKNOWN";
        }
    }

    public static boolean isSelectStatement(Statement stmt) {
        return stmt instanceof Select;
    }

    private static String removeComments(String sql) {
        String cleaned = sql.replaceAll("--.*?\\n", " ");
        cleaned = cleaned.replaceAll("/\\*.*?\\*/", " ");
        return cleaned.replaceAll("\\s+", " ").trim();
    }
}
