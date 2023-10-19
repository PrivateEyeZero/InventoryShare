package silverassist.inventoryshare.mysql;

import java.util.Map;

public class SqlManager {
    public static final String PLAYER_INV_TABLE_NAME = "playerinv";
    public static final String ENDER_INV_TABLE_NAME = "enderinv";
    public static final String LOG_TABLE_NAME = "log";

    private final String URL;
    private final String DATABASE_NAME;
    private final String USER;
    private final String PASS;

    private Sql sql = null;

    public SqlManager(String url, String databaseName, String user, String pass){
        this.URL = url;
        this.DATABASE_NAME = databaseName;
        this.USER = user;
        this.PASS = pass;
        if(url==null || databaseName==null || user==null || pass==null){
            System.err.println("databaseのurl, name, user, passを全て入力してください");
            return;
        }
        setup();
    }

    public Sql getSql(){return sql;}

    public void setup() {
        Map<String,String> tableAndDefDataMap = Map.of(
                PLAYER_INV_TABLE_NAME,"(uuid VARCHAR(40) NOT NULL PRIMARY KEY, items json, lastJoin BIGINT, lastLeave BIGINT, lastServer TEXT)",
                ENDER_INV_TABLE_NAME,"(uuid VARCHAR(40) NOT NULL PRIMARY KEY, items json)",
                LOG_TABLE_NAME,"(uuid VARCHAR(40) , items json, time BIGINT, type TEXT)"
        );
        sql = new Sql(URL,DATABASE_NAME,USER,PASS,PLAYER_INV_TABLE_NAME,tableAndDefDataMap);

    }

}
