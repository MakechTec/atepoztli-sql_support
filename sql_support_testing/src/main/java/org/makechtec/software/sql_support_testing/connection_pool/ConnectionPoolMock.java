package org.makechtec.software.sql_support_testing.connection_pool;


import org.makechtec.software.sql_support.ConnectionPool;
import org.makechtec.software.sql_support.PoolConnectionBorrower;
import org.makechtec.software.sql_support.PooledConnection;

import java.sql.*;
import java.util.Objects;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class ConnectionPoolMock extends ConnectionPool {
    
    private Exception exceptionToForce;
    private ResultSet resultSetMock;
    private PooledConnection pooledConnection;
    private Connection nativeConnection;

    public ConnectionPoolMock() {
        super(1, () -> mock(PooledConnection.class));
    }
    
    @Override
    public void provide(PoolConnectionBorrower borrower) throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        
        if(Objects.nonNull(exceptionToForce)) {
            triggerException();
        }

        pooledConnection = createPooledConnection();

        borrower.borrowConnection(pooledConnection);
    }

    private PooledConnection createPooledConnection() throws SQLException {

        var pooledConnection = mock(PooledConnection.class);

        when(pooledConnection.nativeConnection())
                .thenReturn(nativeConnection);

        when(pooledConnection.isUsable())
                .thenReturn(true);
        
        return pooledConnection;
    }

    public void initializeDefaultMockNativeConnection() throws SQLException {
        doNothing().when(resultSetMock).close();

        var preparedStatement = createDefaultPreparedStatement();

        when(preparedStatement.getResultSet())
                .thenReturn(resultSetMock);
        
        nativeConnection = mock(Connection.class);

        when(nativeConnection.prepareStatement(any()))
                .thenReturn(preparedStatement);

        when(nativeConnection.prepareStatement(anyString(), anyInt()))
                .thenReturn(preparedStatement);

        var statement = createDefaultStatement();

        when(statement.getResultSet())
                .thenReturn(resultSetMock);

        when(nativeConnection.createStatement())
                .thenReturn(statement);
        
    }

    private PreparedStatement createDefaultPreparedStatement() throws SQLException {
        var preparedStatement = mock(PreparedStatement.class);

        when(preparedStatement.execute(anyString())).thenReturn(true);
        when(preparedStatement.execute()).thenReturn(true);
        when(preparedStatement.executeQuery()).thenReturn(resultSetMock);

        when(preparedStatement.executeUpdate()).thenReturn(1);
        when(preparedStatement.executeUpdate(anyString())).thenReturn(1);

        doNothing().when(preparedStatement).close();
        return preparedStatement;
    }

    private Statement createDefaultStatement() throws SQLException {
        var preparedStatement = mock(Statement.class);

        when(preparedStatement.execute(anyString())).thenReturn(true);
        when(preparedStatement.executeQuery(anyString())).thenReturn(resultSetMock);

        when(preparedStatement.executeUpdate(anyString())).thenReturn(1);
        when(preparedStatement.executeUpdate(anyString())).thenReturn(1);

        doNothing().when(preparedStatement).close();
        return preparedStatement;
    }

    private void triggerException() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        if(exceptionToForce instanceof SQLException) {
            throw (SQLException) exceptionToForce;
        }else if(exceptionToForce instanceof ClassNotFoundException) {
            throw (ClassNotFoundException) exceptionToForce;
        }else if(exceptionToForce instanceof InstantiationException) {
            throw (InstantiationException) exceptionToForce;
        }else if(exceptionToForce instanceof IllegalAccessException) {
            throw (IllegalAccessException) exceptionToForce;
        }else {
            throw new RuntimeException("Bad exception type has been provided");
        }
    }

    public ResultSet getResultSetMock() {
        return resultSetMock;
    }

    public void setResultSetMock(ResultSet resultSetMock) {
        this.resultSetMock = resultSetMock;
    }

    public Exception getExceptionToForce() {
        return exceptionToForce;
    }

    public void setExceptionToForce(Exception exceptionToForce) {
        this.exceptionToForce = exceptionToForce;
    }

    public Connection getNativeConnection() {
        return nativeConnection;
    }

    public void setNativeConnection(Connection nativeConnection) {
        this.nativeConnection = nativeConnection;
    }
}
