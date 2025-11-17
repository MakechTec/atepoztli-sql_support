package org.makechtec.software.sql_support;

import java.sql.SQLException;

@FunctionalInterface
public interface PoolConnectionBorrower {

    void borrowConnection(PooledConnection pooledConnection) throws SQLException;

}
