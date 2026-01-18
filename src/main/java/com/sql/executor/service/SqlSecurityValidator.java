package com.sql.executor.service;

import com.sql.executor.config.SqlExecutorProperties;
import com.sql.executor.exception.SqlSecurityException;
import com.sql.executor.parser.FunctionExtractor;
import com.sql.executor.parser.JSQLParserHelper;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Service
public class SqlSecurityValidator {

    private static final Logger logger = LoggerFactory.getLogger(SqlSecurityValidator.class);

    @Autowired
    private SqlExecutorProperties properties;

    public void validate(String sqlScript) {
        if (sqlScript == null || sqlScript.trim().isEmpty()) {
            throw new SqlSecurityException("SQL script cannot be empty");
        }

        validateScriptLength(sqlScript);
        validateSqlInjection(sqlScript);
        validateDangerousKeywords(sqlScript);
        validateDangerousFunctions(sqlScript);

        List<Statement> statements = JSQLParserHelper.parseStatements(sqlScript);
        validateFunctions(statements);
        validateStatementTypes(statements);

        logger.info("SQL script passed security validation");
    }

    private void validateScriptLength(String sqlScript) {
        int maxLength = properties.getMaxScriptLength();
        if (sqlScript.length() > maxLength) {
            throw new SqlSecurityException(
                String.format("SQL script length %d exceeds maximum allowed length %d", 
                sqlScript.length(), maxLength)
            );
        }
    }

    private void validateSqlInjection(String sqlScript) {
        String[] injectionPatterns = {
            "(?i)\\bcase\\s+when\\s+.+\\s+then\\s+",
            "(?i)\\bwaitfor\\s+delay\\b",
            "(?i)\\bbenchmark\\s*\\(\\s*\\d+\\s*,\\s*",
            "(?i)\\bselect\\s+.+\\s+into\\s+(outfile|dumpfile)",
            "(?i)\\b(or|and)\\s+\\d+\\s*=\\s*\\d+",
            "(?i)\\b(or|and)\\s+['\"]?\\w+['\"]?\\s*=\\s*['\"]?\\w+['\"]?",
            "(?i)\\b(exec|execute)\\s*\\(",
            "(?i)\\b(xp_|sp_)\\w+",
            "(?i)\\bpg_sleep\\s*\\(",
        };

        for (String pattern : injectionPatterns) {
            if (sqlScript.matches(".*" + pattern + ".*")) {
                throw new SqlSecurityException(
                    "Potential SQL injection detected",
                    "SQL_INJECTION"
                );
            }
        }
    }

    private void validateDangerousKeywords(String sqlScript) {
        List<String> dangerousKeywords = properties.getDangerousKeywords();
        String upperSql = sqlScript.toUpperCase();

        for (String keyword : dangerousKeywords) {
            if (upperSql.contains(keyword.toUpperCase())) {
                throw new SqlSecurityException(
                    "Dangerous keyword detected: " + keyword,
                    "DANGEROUS_KEYWORD"
                );
            }
        }
    }

    private void validateDangerousFunctions(String sqlScript) {
        List<String> dangerousFunctions = properties.getDangerousFunctions();
        String upperSql = sqlScript.toUpperCase();

        for (String function : dangerousFunctions) {
            String pattern = function.toUpperCase() + "\\s*\\(";
            if (upperSql.contains(pattern)) {
                throw new SqlSecurityException(
                    "Dangerous function detected: " + function,
                    "DANGEROUS_FUNCTION"
                );
            }
        }
    }

    private void validateFunctions(List<Statement> statements) {
        Set<String> functionWhitelist = properties.getFunctionWhitelist();
        
        for (Statement stmt : statements) {
            Set<String> functions = FunctionExtractor.extractFunctions(stmt.toString());
            
            for (String functionName : functions) {
                if (!functionWhitelist.contains(functionName)) {
                    throw new SqlSecurityException(
                        "Function '" + functionName + "' is not in allowed function whitelist",
                        "FUNCTION_NOT_IN_WHITELIST"
                    );
                }
            }
        }
    }

    private void validateStatementTypes(List<Statement> statements) {
        List<String> allowedTypes = properties.getAllowedStatementTypes();
        
        for (Statement stmt : statements) {
            String type = JSQLParserHelper.getStatementType(stmt);
            
            boolean isAllowed = false;
            for (String allowedType : allowedTypes) {
                if (type.equalsIgnoreCase(allowedType)) {
                    isAllowed = true;
                    break;
                }
            }

            if (!isAllowed) {
                throw new SqlSecurityException(
                    "Statement type '" + type + "' is not allowed",
                    "STATEMENT_TYPE_NOT_ALLOWED"
                );
            }
        }
    }
}
