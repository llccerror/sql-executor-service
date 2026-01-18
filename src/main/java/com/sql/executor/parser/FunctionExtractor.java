package com.sql.executor.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FunctionExtractor {

    private static final Logger logger = LoggerFactory.getLogger(FunctionExtractor.class);

    private static final Pattern COMMENT_PATTERN = Pattern.compile("--.*?\\n|/\\*.*?\\*/", Pattern.DOTALL);
    private static final Pattern STRING_LITERAL_PATTERN = Pattern.compile("'[^']*'", Pattern.DOTALL);
    private static final Pattern IDENTIFIER_PATTERN = Pattern.compile("\"[^\"]*\"", Pattern.DOTALL);
    private static final Pattern FUNCTION_PATTERN = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\s*\\(([^)]*)\\)", Pattern.CASE_INSENSITIVE);

    private static final String[] SQL_KEYWORDS = {
        "SELECT", "FROM", "WHERE", "GROUP", "BY", "ORDER", "HAVING",
        "LIMIT", "OFFSET", "INSERT", "INTO", "VALUES", "UPDATE", "SET",
        "DELETE", "CREATE", "TABLE", "DROP", "ALTER", "ADD", "COLUMN",
        "PRIMARY", "KEY", "FOREIGN", "REFERENCES", "UNIQUE", "INDEX",
        "INT", "INTEGER", "VARCHAR", "CHAR", "TEXT", "BOOLEAN", "FLOAT",
        "DOUBLE", "DECIMAL", "DATE", "TIME", "TIMESTAMP", "JSON", "JSONB",
        "NULL", "NOT", "DEFAULT", "AUTO_INCREMENT", "SERIAL", "BIGINT",
        "SMALLINT", "TINYINT", "REAL", "NUMERIC", "BLOB", "CLOB",
        "LONGTEXT", "MEDIUMTEXT", "TINYTEXT", "ENUM", "SET", "AS", "DISTINCT",
        "AND", "OR", "IN", "NOT", "EXISTS", "BETWEEN", "LIKE", "IS", "ON",
        "JOIN", "INNER", "OUTER", "LEFT", "RIGHT", "FULL", "CROSS", "NATURAL",
        "CASE", "WHEN", "THEN", "ELSE", "END", "UNION", "ALL", "ASC", "DESC"
    };

    public static Set<String> extractFunctions(String sql) {
        Set<String> functions = new HashSet<>();
        
        String normalizedSql = normalizeSql(sql);
        Matcher matcher = FUNCTION_PATTERN.matcher(normalizedSql);
        
        while (matcher.find()) {
            String functionName = matcher.group(1).toUpperCase();
            String arguments = matcher.group(2).trim();
            
            if (!isSqlKeyword(functionName) && !isTableNamePattern(arguments)) {
                functions.add(functionName);
            }
        }
        
        return functions;
    }

    private static boolean isTableNamePattern(String arguments) {
        if (arguments.isEmpty()) {
            return false;
        }
        
        String[] args = arguments.split("\\s*,\\s*");
        for (String arg : args) {
            arg = arg.trim();
            if (arg.isEmpty()) continue;
            
            if (arg.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
                return true;
            }
        }
        
        return false;
    }

    private static String normalizeSql(String sql) {
        String normalized = sql;
        normalized = COMMENT_PATTERN.matcher(normalized).replaceAll(" ");
        normalized = STRING_LITERAL_PATTERN.matcher(normalized).replaceAll("''");
        normalized = IDENTIFIER_PATTERN.matcher(normalized).replaceAll("\"\"");
        return normalized;
    }

    private static boolean isSqlKeyword(String word) {
        for (String keyword : SQL_KEYWORDS) {
            if (keyword.equalsIgnoreCase(word)) {
                return true;
            }
        }
        return false;
    }
}
