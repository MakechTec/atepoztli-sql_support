package org.makechtec.software.sql_support;

import java.sql.SQLException;
import java.util.Optional;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.logging.Logger;

public class ConnectionPool {
    
    private static final Logger LOG = Logger.getLogger(ConnectionPool.class.getName());

    private final int quantityOfConnections;
    private final BlockingDeque<PooledConnection> deque = new LinkedBlockingDeque<>();
    private final PooledConnectionCreator creator;

    public ConnectionPool(int quantityOfConnections, PooledConnectionCreator creator) {
        this.quantityOfConnections = quantityOfConnections;
        this.creator = creator;
    }

    public void boot() throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {

        for (int i = 0; i < quantityOfConnections; i++) {


            PooledConnection connection = creator.create();

            if (!connection.isUsable()) {
                throw new RuntimeException("Connection is not usable");
            }

            deque.add(connection);
        }

    }

    public void provide(PoolConnectionBorrower borrower) throws SQLException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        
        if(deque.isEmpty()) {
            throw new SQLException("The pool is empty, possibly because the boot method has not been called yet.");
        }

        var optionalConnection = getFromPool();
        
        if (optionalConnection.isEmpty()) return;
        
        var connection = optionalConnection.get();

        if( !connection.isUsable()){
            
            try {
                connection.close();
            }catch (SQLException e){
                LOG.warning("Error closing connection");
                LOG.warning(e.getMessage());
            }
            
            regenerateConnection();
            
            optionalConnection = getFromPool();

            if (optionalConnection.isEmpty()) return;
            
            connection = optionalConnection.get();
        }

        try {
            borrower.borrowConnection(connection);
            giveBack(connection);
        } catch (SQLException e) {
            connection.close();
            regenerateConnection();
            throw e;
        }

    }

    private Optional<PooledConnection> getFromPool() {
        
        try {

            PooledConnection connection;
            
            if ((deque.size() % 2) != 0) {
                connection = deque.takeFirst();
            } else {
                connection = deque.takeLast();
            }

            return Optional.of(connection);
            
        } catch (InterruptedException e) {
            LOG.warning("Interrupted while waiting for a connection not executed the rest of the \"provide\" method");
            LOG.warning(e.getMessage());
            return Optional.empty();
        }
        
    }

    public void giveBack(PooledConnection pooledConnection) {
        deque.add(pooledConnection);
    }

    public int availableConnections() {
        return deque.size();
    }

    private void regenerateConnection() throws SQLException {

        try {
            deque.add(creator.create());
        } catch (ClassNotFoundException | IllegalAccessException | InstantiationException ex) {
            throw new SQLException(ex);
        }

    }

}
