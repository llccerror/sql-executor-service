package com.sql.executor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@ConfigurationProperties(prefix = "sql.executor")
@Validated
public class SqlExecutorProperties {

    @Min(1)
    @Max(100000)
    private int maxScriptLength = 10000;

    @Min(1)
    @Max(300)
    private int queryTimeout = 30;

    @Min(1)
    @Max(1000000)
    private int maxResultRows = 1000;

    private int maxStringLength = 1000;
    private int maxNestingLevel = 5;
    private int maxUnionCount = 3;
    private int maxJoinCount = 5;
    private List<String> allowedStatementTypes = new ArrayList<>();
    private List<String> dangerousKeywords = new ArrayList<>();
    private List<String> dangerousFunctions = new ArrayList<>();
    private Set<String> functionWhitelist = new HashSet<>();

    public int getMaxScriptLength() {
        return maxScriptLength;
    }

    public void setMaxScriptLength(int maxScriptLength) {
        this.maxScriptLength = maxScriptLength;
    }

    public int getQueryTimeout() {
        return queryTimeout;
    }

    public void setQueryTimeout(int queryTimeout) {
        this.queryTimeout = queryTimeout;
    }

    public int getMaxResultRows() {
        return maxResultRows;
    }

    public void setMaxResultRows(int maxResultRows) {
        this.maxResultRows = maxResultRows;
    }

    public int getMaxStringLength() {
        return maxStringLength;
    }

    public void setMaxStringLength(int maxStringLength) {
        this.maxStringLength = maxStringLength;
    }

    public int getMaxNestingLevel() {
        return maxNestingLevel;
    }

    public void setMaxNestingLevel(int maxNestingLevel) {
        this.maxNestingLevel = maxNestingLevel;
    }

    public int getMaxUnionCount() {
        return maxUnionCount;
    }

    public void setMaxUnionCount(int maxUnionCount) {
        this.maxUnionCount = maxUnionCount;
    }

    public int getMaxJoinCount() {
        return maxJoinCount;
    }

    public void setMaxJoinCount(int maxJoinCount) {
        this.maxJoinCount = maxJoinCount;
    }

    public List<String> getAllowedStatementTypes() {
        return allowedStatementTypes;
    }

    public void setAllowedStatementTypes(List<String> allowedStatementTypes) {
        this.allowedStatementTypes = allowedStatementTypes;
    }

    public List<String> getDangerousKeywords() {
        return dangerousKeywords;
    }

    public void setDangerousKeywords(List<String> dangerousKeywords) {
        this.dangerousKeywords = dangerousKeywords;
    }

    public List<String> getDangerousFunctions() {
        return dangerousFunctions;
    }

    public void setDangerousFunctions(List<String> dangerousFunctions) {
        this.dangerousFunctions = dangerousFunctions;
    }

    public Set<String> getFunctionWhitelist() {
        return functionWhitelist;
    }

    public void setFunctionWhitelist(Set<String> functionWhitelist) {
        this.functionWhitelist = functionWhitelist;
    }
}
