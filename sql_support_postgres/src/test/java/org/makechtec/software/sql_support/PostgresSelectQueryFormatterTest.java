package org.makechtec.software.sql_support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PostgresSelectQueryFormatterTest {

    @Test
    void get() {
        
        var formatter = new PostgresSelectQueryFormatter();
        
        var query = formatter.columns("id", "name")
                .schema("my_app_schema")
                .table("users")
                .where("id = ?")
                .get();
        
        var expected = "SELECT id, name FROM my_app_schema.users WHERE id = ? ;";
        
        assertEquals(expected, query);
        
    }
}