package org.makechtec.software.sql_support.query_process;

import org.makechtec.software.sql_support.ConnectionInformation;
import org.makechtec.software.sql_support.SQLSupport;
import org.makechtec.software.sql_support.query_process.statement.StatementInformation;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public class QueryCaller {

    private final ConnectionInformation connectionInformation;
    private final StatementInformation statementInformation;

    public QueryCaller(ConnectionInformation connectionInformation, StatementInformation statementInformation) {
        this.connectionInformation = connectionInformation;
        this.statementInformation = statementInformation;
    }

    public void call(QueryConsumer consumer) {

        var support = new SQLSupport(connectionInformation);

        support.runSQLQuery(connection -> {
            if (statementInformation.isPrepared()) {
                var preparedStatement = this.createPreparedStatement(statementInformation, connection);

                preparedStatement.execute();

                var resultSet = preparedStatement.getResultSet();

                consumer.consumeResultSet(resultSet);

                resultSet.close();
                preparedStatement.close();

            } else {
                var statement = connection.createStatement();

                statement.execute(statementInformation.getQueryString());

                var resultSet = statement.getResultSet();

                consumer.consumeResultSet(resultSet);

                resultSet.close();
                statement.close();
            }
        });

    }

    public void callUpdate() {


        var support = new SQLSupport(connectionInformation);

        support.runSQLQuery(connection -> {
            if (statementInformation.isPrepared()) {
                var preparedStatement = this.createPreparedStatement(statementInformation, connection);

                preparedStatement.executeUpdate();

                preparedStatement.close();

            } else {
                var statement = connection.createStatement();

                statement.executeUpdate(statementInformation.getQueryString());

                statement.close();
            }
        });
    }

    private PreparedStatement createPreparedStatement(StatementInformation statementInformation, Connection connection) throws SQLException {
        var statement = connection.prepareStatement(statementInformation.getQueryString());

        statementInformation.getParams().forEach(param -> {

            try {
                switch (param.type()) {
                    case TYPE_STRING -> statement.setString(param.position(), (String) param.value());
                    case TYPE_INTEGER -> statement.setInt(param.position(), (int) param.value());
                    case TYPE_FLOAT -> statement.setFloat(param.position(), (float) param.value());
                    case TYPE_LONG -> statement.setLong(param.position(), (long) param.value());
                    case TYPE_BIG_DECIMAL -> statement.setBigDecimal(param.position(), (BigDecimal) param.value());
                    case TYPE_DOUBLE -> statement.setDouble(param.position(), (double) param.value());
                    case TYPE_BINARY_STRING -> statement.setBytes(param.position(), (byte[]) param.value());
                    case TYPE_BINARY_SINGLE -> statement.setByte(param.position(), (byte) param.value());
                    case TYPE_BOOLEAN -> statement.setBoolean(param.position(), (boolean) param.value());
                    case TYPE_TIMESTAMP -> statement.setTimestamp(param.position(), (java.sql.Timestamp) param.value());
                    case TYPE_UUID -> statement.setObject(param.position(), param.value(), Types.OTHER);
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

        });

        return statement;
    }

}
