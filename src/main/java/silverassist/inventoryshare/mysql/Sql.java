package silverassist.inventoryshare.mysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

public class Sql {
    public final String TABLE_NAME;

    private final String URL;
    private final String DATABASE_NAME;
    private final String USER;
    private final String PASS;

    public Sql(String url, String databaseName, String user, String pass, String tableName, Map<String,String> defaultData){
        this.URL = url;
        this.DATABASE_NAME = databaseName;
        this.USER = user;
        this.PASS = pass;
        this.TABLE_NAME = tableName;
        try {
            Connection con = connect();
            Statement st = con.createStatement();
            for(String table : defaultData.keySet())st.executeUpdate("CREATE TABLE IF NOT EXISTS "+table+" "+defaultData.get(table)+";");
            st.close();
            con.close();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    public Connection open(){
        if(URL==null || DATABASE_NAME==null || USER==null || PASS == null || TABLE_NAME == null){
            System.out.println(URL+" - "+DATABASE_NAME+" - "+USER+" - "+!(PASS==null)+" - "+TABLE_NAME);
            System.err.println("データベースの接続に必要な情報が不足しています");
            return null;
        }

        try{
            return connect();
        }catch (SQLException e){
            e.printStackTrace();
            return null;
        }
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:mysql://"+URL+"/"+DATABASE_NAME+"?allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useSSL=false",
                USER,
                PASS
        );
    }
}
