package org.makechtec.software.sql_support.format;

import org.jetbrains.annotations.NotNull;

public record WhereClause(
        int position,
        WhereClauseType type,
        String key,
        String operator,
        String value
) implements Comparable<WhereClause> {
    
    @Override
    public @NotNull String toString() {
        return String.format("%s %s %s", key, operator, value);
    }


    @Override
    public int compareTo(@NotNull WhereClause o) {
        return Integer.compare(position, o.position);
    }
    
}
