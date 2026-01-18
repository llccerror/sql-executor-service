package com.sql.executor.service;

import com.sql.executor.parser.JSQLParserHelper;
import com.sql.executor.exception.SqlExecutionException;
import net.sf.jsqlparser.statement.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SqlParserService {

    private static final Logger logger = LoggerFactory.getLogger(SqlParserService.class);

    public List<Statement> parseStatements(String sqlScript) {
        if (sqlScript == null || sqlScript.trim().isEmpty()) {
            throw new SqlExecutionException("SQL script cannot be empty");
        }

        try {
            List<Statement> statements = JSQLParserHelper.parseStatements(sqlScript);
            logger.debug("Parsed {} SQL statements from script", statements.size());
            return statements;
        } catch (Exception e) {
            throw new SqlExecutionException("Failed to parse SQL script: " + e.getMessage(), e);
        }
    }

    public boolean isLastStatementSelect(String sqlScript) {
        List<Statement> statements = parseStatements(sqlScript);
        if (statements.isEmpty()) {
            return false;
        }

        Statement lastStatement = statements.get(statements.size() - 1);
        return isSelectStatement(lastStatement);
    }

    public Statement getLastStatement(String sqlScript) {
        List<Statement> statements = parseStatements(sqlScript);
        if (statements.isEmpty()) {
            throw new SqlExecutionException("No statements found in SQL script");
        }
        return statements.get(statements.size() - 1);
    }

    public List<Statement> getNonSelectStatements(String sqlScript) {
        List<Statement> statements = parseStatements(sqlScript);
        List<Statement> nonSelectStatements = new ArrayList<>();

        if (statements.isEmpty()) {
            return nonSelectStatements;
        }

        for (int i = 0; i < statements.size() - 1; i++) {
            nonSelectStatements.add(statements.get(i));
        }

        return nonSelectStatements;
    }

    public String getStatementType(Statement statement) {
        if (statement == null) {
            return "UNKNOWN";
        }
        return JSQLParserHelper.getStatementType(statement);
    }

    public boolean isSelectStatement(Statement statement) {
        if (statement == null) {
            return false;
        }
        return JSQLParserHelper.isSelectStatement(statement);
    }

    public String normalizeStatement(String statement) {
        if (statement == null || statement.trim().isEmpty()) {
            return "";
        }
        return statement.trim();
    }
}
