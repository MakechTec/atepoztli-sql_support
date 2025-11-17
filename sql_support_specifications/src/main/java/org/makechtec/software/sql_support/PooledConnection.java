package org.makechtec.software.sql_support;

import java.sql.Connection;
import java.sql.SQLException;

public interface PooledConnection {

    boolean isUsable();

    Connection nativeConnection();

    void close() throws SQLException;

}
