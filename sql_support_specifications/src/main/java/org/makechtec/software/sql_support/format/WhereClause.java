package org.makechtec.software.sql_support.format;

public record WhereClause(
        int position,
        WhereClauseType type,
        String key,
        String operator,
        String value
) implements Comparable<WhereClause> {
    
    @Override
    public String toString() {
        return String.format("%s %s %s", key, operator, value);
    }


    @Override
    public int compareTo( WhereClause o) {
        return Integer.compare(position, o.position);
    }
    
}
