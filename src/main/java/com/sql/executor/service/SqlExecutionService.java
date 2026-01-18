package com.sql.executor.service;

import com.sql.executor.config.SqlExecutorProperties;
import com.sql.executor.dto.QueryResult;
import com.sql.executor.dto.SqlExecutionResponse;
import com.sql.executor.exception.SqlExecutionException;
import com.sql.executor.exception.SqlSecurityException;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.List;

@Service
public class SqlExecutionService {

    private static final Logger logger = LoggerFactory.getLogger(SqlExecutionService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private SqlSecurityValidator securityValidator;

    @Autowired
    private SqlParserService parserService;

    @Autowired
    private SqlExecutorProperties properties;

    private JdbcTemplate createJdbcTemplateForQuery() {
        JdbcTemplate template = new JdbcTemplate(dataSource);
        template.setQueryTimeout(properties.getQueryTimeout());
        return template;
    }

    @Transactional
    public SqlExecutionResponse executeSqlScript(String sqlScript) {
        long startTime = System.currentTimeMillis();

        try {
            logger.info("Starting SQL script execution");
            logger.debug("SQL Script: {}", sqlScript);

            securityValidator.validate(sqlScript);

            List<Statement> statements = parserService.parseStatements(sqlScript);
            boolean lastIsSelect = parserService.isLastStatementSelect(sqlScript);

            int totalAffectedRows = 0;
            QueryResult queryResult = null;

            if (lastIsSelect) {
                List<Statement> nonSelectStatements = parserService.getNonSelectStatements(sqlScript);
                
                for (Statement stmt : nonSelectStatements) {
                    int affectedRows = executeNonQuery(stmt.toString());
                    totalAffectedRows += affectedRows;
                    logger.debug("Executed non-SELECT statement, affected rows: {}", affectedRows);
                }

                Statement selectStatement = parserService.getLastStatement(sqlScript);
                queryResult = executeQuery(selectStatement.toString());
                logger.info("SELECT query returned {} rows", queryResult.getRowCount());

                long executionTime = System.currentTimeMillis() - startTime;
                SqlExecutionResponse response = SqlExecutionResponse.success(
                    "SQL script executed successfully", queryResult
                );
                response.setExecutionTime(executionTime);
                response.setAffectedRows(totalAffectedRows);
                return response;

            } else {
                for (Statement stmt : statements) {
                    int affectedRows = executeNonQuery(stmt.toString());
                    totalAffectedRows += affectedRows;
                    logger.debug("Executed statement, affected rows: {}", affectedRows);
                }

                long executionTime = System.currentTimeMillis() - startTime;
                SqlExecutionResponse response = SqlExecutionResponse.success(
                    "SQL script executed successfully", totalAffectedRows
                );
                response.setExecutionTime(executionTime);
                return response;
            }

        } catch (SqlSecurityException e) {
            logger.error("Security validation failed: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("SQL execution failed: {}", e.getMessage(), e);
            throw new SqlExecutionException("SQL execution failed: " + e.getMessage(), e);
        }
    }

    private int executeNonQuery(String sql) {
        try {
            jdbcTemplate.setQueryTimeout(properties.getQueryTimeout());
            int result = jdbcTemplate.update(sql);
            logger.debug("Executed statement: {}, affected rows: {}", sql, result);
            return result;
        } catch (Exception e) {
            logger.error("Failed to execute statement: {}", sql, e);
            throw new SqlExecutionException("Failed to execute statement: " + e.getMessage(), e);
        }
    }

    private QueryResult executeQuery(String sql) {
        try {
            JdbcTemplate queryTemplate = createJdbcTemplateForQuery();
            
            QueryResult queryResult = new QueryResult();
            List<String> columns = new ArrayList<>();
            List<List<Object>> rows = new ArrayList<>();

            queryTemplate.query(sql, rs -> {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();

                if (columns.isEmpty()) {
                    for (int i = 1; i <= columnCount; i++) {
                        columns.add(metaData.getColumnName(i));
                    }
                    queryResult.setColumns(columns);
                }

                List<Object> row = new ArrayList<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.add(rs.getObject(i));
                }
                rows.add(row);

                if (rows.size() >= properties.getMaxResultRows()) {
                    logger.warn("Reached maximum result rows limit: {}", properties.getMaxResultRows());
                    return false;
                }
                return true;
            });

            queryResult.setRows(rows);
            queryResult.setRowCount(rows.size());

            logger.info("Query executed successfully, returned {} rows", rows.size());
            return queryResult;

        } catch (Exception e) {
            logger.error("Failed to execute query: {}", sql, e);
            throw new SqlExecutionException("Failed to execute query: " + e.getMessage(), e);
        }
    }

    public void testConnection() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            logger.info("Database connection test successful");
        } catch (Exception e) {
            logger.error("Database connection test failed", e);
            throw new SqlExecutionException("Database connection test failed: " + e.getMessage(), e);
        }
    }
}
