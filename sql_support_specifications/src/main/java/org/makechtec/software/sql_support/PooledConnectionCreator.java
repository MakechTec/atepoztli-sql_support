package org.makechtec.software.sql_support;

import java.sql.SQLException;

@FunctionalInterface
public interface PooledConnectionCreator {

    PooledConnection create() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException;

}
