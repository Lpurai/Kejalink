package com.example.kejalink;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Connect {
    public static Connection connection(){
        Connection con;
        String url = "jdbc:mysql://localhost:3306/kejalink_db";
        String user = "root";
        String password = "";
        try{
            con = DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return con;
    }
}
