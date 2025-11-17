package org.makechtec.software.sql_support;


import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQLPooledConnectionCreator implements PooledConnectionCreator {

    private final ConnectionInformation connectionInformation;

    public MySQLPooledConnectionCreator(ConnectionInformation connectionInformation) {
        this.connectionInformation = connectionInformation;
    }

    @Override
    public PooledConnection create() throws ClassNotFoundException, SQLException, InstantiationException, IllegalAccessException {

        Class.forName("com.mysql.cj.jdbc.Driver").newInstance();

        var url = "jdbc:mysql://" +
                connectionInformation.hostname() +
                ":" + connectionInformation.port() +
                "/" + connectionInformation.database();

        var successConnection = DriverManager.getConnection(url, connectionInformation.user(), connectionInformation.password());

        return new MySQLPooledConnection(successConnection);
    }
}
