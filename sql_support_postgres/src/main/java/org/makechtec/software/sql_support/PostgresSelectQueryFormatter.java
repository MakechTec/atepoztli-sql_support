package org.makechtec.software.sql_support;

import org.makechtec.software.sql_support.format.SQLSelectQueryFormatter;
import org.makechtec.software.sql_support.format.WhereClause;
import org.makechtec.software.sql_support.format.WhereClauseType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

public class PostgresSelectQueryFormatter implements SQLSelectQueryFormatter {
    
    private final ArrayList<String> columns = new ArrayList<>();
    private String table;
    private String schema;
    private final ArrayList<WhereClause> whereClauses = new ArrayList<>();
    private String restOfQuery;

    @Override
    public PostgresSelectQueryFormatter columns(String... columns) {

        this.columns.addAll(Arrays.asList(columns));
        
        return this;
    }

    @Override
    public PostgresSelectQueryFormatter table(String table) {
        
        this.table = table;
        
        return this;
    }
    
    @Override
    public PostgresSelectQueryFormatter where(String condition) {
        return whereAnd(condition);
    }

    @Override
    public PostgresSelectQueryFormatter whereAnd(String condition) {
        
        var conditionInfo = condition.trim().split("\\s+");
        
        this.whereClauses.add(new WhereClause(
                whereClauses.size(),
                WhereClauseType.AND,
                conditionInfo[0],
                conditionInfo[1],
                conditionInfo[2]
        ));
        return this;
    }

    @Override
    public PostgresSelectQueryFormatter whereOr(String condition) {
        var conditionInfo = condition.split("\\s+");

        this.whereClauses.add(new WhereClause(
                whereClauses.size(),
                WhereClauseType.OR,
                conditionInfo[0],
                conditionInfo[1],
                conditionInfo[2]
        ));
        return this;
    }
    
    @Override
    public PostgresSelectQueryFormatter append(String statement){
        this.restOfQuery = statement;
        return this;
    }

    @Override
    public String get() {
        
        var queryStringBuilder = new StringBuilder("SELECT ");
        
        columns.stream().forEachOrdered(column -> queryStringBuilder.append(column).append(", "));
        
        queryStringBuilder.deleteCharAt(queryStringBuilder.length() - 2);
        queryStringBuilder.append("FROM ");
        queryStringBuilder.append(schema).append(".").append(table).append(" WHERE ");
        
        whereClauses.stream()
                .sorted()
                .forEachOrdered(clause -> {

                    queryStringBuilder.append(clause);
                    
                    if(clause.position() >= whereClauses.size() -1) {
                        queryStringBuilder.append(" ");
                        return;
                    }
                    
                    var type = clause.type().equals(WhereClauseType.AND) ? " AND " : " OR ";
                    
                    queryStringBuilder.append(type);
                    
                });
        
        if(Objects.nonNull(restOfQuery)) {
            queryStringBuilder.append(restOfQuery);
        }
        
        queryStringBuilder.append(";");
        
        return queryStringBuilder.toString();
    }
    
    public PostgresSelectQueryFormatter schema(String schema) {
        this.schema = schema;
        return this;
    }
    
}
