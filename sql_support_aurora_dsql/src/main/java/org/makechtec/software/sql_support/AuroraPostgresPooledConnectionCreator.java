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
        Properties props = new Properties();
        props.setProperty("user", user);


        String url = "jdbc:aws-dsql:postgresql://" + endpoint;

        var nativeConnection = DriverManager.getConnection(url, props);
        
        return new AuroraPostgresPooledConnection(nativeConnection);
    }
    
    
}
