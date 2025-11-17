package org.makechtec.software.sql_support.format;

public interface SQLSelectQueryFormatter {
    
    SQLSelectQueryFormatter columns(String... columns);
    
    SQLSelectQueryFormatter table(String table);
    
    SQLSelectQueryFormatter whereAnd(String condition);
    
    SQLSelectQueryFormatter whereOr(String condition);
    
    SQLSelectQueryFormatter where(String condition);
    
    SQLSelectQueryFormatter append(String statement);
    
    String get();
    
}
