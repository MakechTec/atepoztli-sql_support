package org.makechtec.software.sql_support;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class AuroraPostgresPooledConnectionCreator implements PooledConnectionCreator{
    
    private final String endpoint;
    private final String user;
    
    public AuroraPostgresPooledConnectionCreator(String endpoint, String user) {
        this.endpoint = endpoint;
        this.user = user;
    }
    
    
    @Override
    public PooledConnection create() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        Class.forName("software.amazon.dsql.jdbc.DSQLConnector");

        String url = "jdbc:aws-dsql:postgresql://" + endpoint + "/postgres?user=" + user;

        var additionalProperties = new Properties();

        additionalProperties.setProperty("sslmode", "verify-full");
        additionalProperties.setProperty("sslfactory", "org.postgresql.ssl.DefaultJavaSSLFactory");
        additionalProperties.setProperty("sslNegotiation", "direct");

        var nativeConnection = DriverManager.getConnection(url, additionalProperties);

        return new AuroraPostgresPooledConnection(nativeConnection);
    }
    
    
}
