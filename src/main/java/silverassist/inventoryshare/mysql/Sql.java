package silverassist.inventoryshare.mysql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Sql {
    public final String TABLE_NAME;

    private final String URL;
    private final String DATABASE_NAME;
    private final String USER;
    private final String PASS;
    private final String CREATE_SQL;

    public Sql(String url, String databaseName, String user, String pass, String tableName, String defaultData){
        this.URL = url;
        this.DATABASE_NAME = databaseName;
        this.USER = user;
        this.PASS = pass;
        this.TABLE_NAME = tableName;
        this.CREATE_SQL = "CREATE TABLE IF NOT EXISTS "+TABLE_NAME+" "+defaultData+";";
    }

    public Connection open(){
        if(URL==null || DATABASE_NAME==null || USER==null || PASS == null || TABLE_NAME == null){
            System.out.println(URL+" - "+DATABASE_NAME+" - "+USER+" - "+!(PASS==null)+" - "+TABLE_NAME);
            System.err.println("データベースの接続に必要な情報が不足しています");
            return null;
        }
        Connection con;
        try{
            con = DriverManager.getConnection(
                    "jdbc:mysql://"+URL+"/"+DATABASE_NAME+"?allowPublicKeyRetrieval=true&characterEncoding=UTF-8&useSSL=false",
                    USER,
                    PASS
            );
            Statement st = con.createStatement();
            st.executeUpdate(CREATE_SQL);
            st.close();
        }catch (SQLException e){
            e.printStackTrace();
            return null;
        }
        return con;
    }
}
