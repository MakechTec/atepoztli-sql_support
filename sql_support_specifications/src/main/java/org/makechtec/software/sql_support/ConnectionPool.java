package org.makechtec.software.sql_support;

import java.sql.SQLException;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.LinkedBlockingDeque;

public class ConnectionPool {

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

        PooledConnection connection;
        
        if(deque.isEmpty()) {
            throw new SQLException("The pool is empty, possibly because the boot method has not been called yet.");
        }

        try {
            if ((deque.size() % 2) != 0) {
                connection = deque.takeFirst();
            } else {
                connection = deque.takeLast();
            }
        } catch (InterruptedException e) {
            return;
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
            throw new RuntimeException(ex);
        }

    }

}
