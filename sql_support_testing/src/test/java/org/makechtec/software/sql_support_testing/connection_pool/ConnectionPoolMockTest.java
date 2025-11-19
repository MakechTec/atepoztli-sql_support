package org.makechtec.software.sql_support_testing.connection_pool;

import org.junit.jupiter.api.Test;
import org.makechtec.software.sql_support.WithPoolEngine;
import org.makechtec.software.sql_support.query_process.statement.ParamType;
import org.mockito.Mockito;

import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class ConnectionPoolMockTest {
    
    
    @Test
    void provideNonPrepared() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        
        var connectionPoolMock = new ConnectionPoolMock();
        
        var resultSetMock = Mockito.mock(ResultSet.class);
        
        when(resultSetMock.getString(anyString()))
                .thenReturn("hello world");
        
        connectionPoolMock.setResultSetMock(resultSetMock);
        
        connectionPoolMock.initializeDefaultMockNativeConnection();
        
        var result = new WithPoolEngine<String>(connectionPoolMock)
                .run(resultSet -> {
                    resultSet.next();
                    
                    return resultSet.getString("hello");
                });
        
        assertEquals("hello world", result);
        
    }

    @Test
    void provideIsPrepared() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {

        var connectionPoolMock = new ConnectionPoolMock();

        var resultSetMock = Mockito.mock(ResultSet.class);

        when(resultSetMock.getString(anyString()))
                .thenReturn("hello world");

        connectionPoolMock.setResultSetMock(resultSetMock);
        
        connectionPoolMock.initializeDefaultMockNativeConnection();

        var result = new WithPoolEngine<String>(connectionPoolMock)
                .isPrepared()
                .run(resultSet -> {
                    resultSet.next();

                    return resultSet.getString("hello");
                });

        assertEquals("hello world", result);

    }

    @Test
    void provideQueryString() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {

        var connectionPoolMock = new ConnectionPoolMock();

        var resultSetMock = Mockito.mock(ResultSet.class);

        when(resultSetMock.getString(anyString()))
                .thenReturn("hello world");

        connectionPoolMock.setResultSetMock(resultSetMock);
        
        connectionPoolMock.initializeDefaultMockNativeConnection();

        var result = new WithPoolEngine<String>(connectionPoolMock)
                .isPrepared()
                .queryString("some query")
                .run(resultSet -> {
                    resultSet.next();

                    return resultSet.getString("hello");
                });

        assertEquals("hello world", result);

    }

    @Test
    void provideParams() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {

        var connectionPoolMock = new ConnectionPoolMock();

        var resultSetMock = Mockito.mock(ResultSet.class);

        when(resultSetMock.getString(anyString()))
                .thenReturn("hello world");

        connectionPoolMock.setResultSetMock(resultSetMock);
        
        connectionPoolMock.initializeDefaultMockNativeConnection();

        var result = new WithPoolEngine<String>(connectionPoolMock)
                .isPrepared()
                .queryString("some query")
                .addParamAtPosition(1, 2, ParamType.TYPE_INTEGER)
                .run(resultSet -> {
                    resultSet.next();

                    return resultSet.getString("hello");
                });

        assertEquals("hello world", result);

    }

}