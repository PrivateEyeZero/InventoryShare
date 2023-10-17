package silverassist.inventoryshare.mysql;

import java.sql.SQLException;

public class Manager {
    private static final String PLAYER_INV_SQL_DEF = "";
    private static final String ENDER_INV_SQL_DEF = "";

    private final String URL;
    private final String DATABASE_NAME;
    private final String USER;
    private final String PASS;

    private Sql playerInvSql = null;
    private Sql enderInvSql = null;

    public Manager(String url, String databaseName, String user, String pass){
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

    public Sql getPlayerInvSql(){return playerInvSql;}
    public Sql getEnderInvSql(){return enderInvSql;}

    public void setup() {
        playerInvSql = new Sql(URL,DATABASE_NAME,USER,PASS,"playerInv","(uuid VARCHAR(40) NOT NULL PRIMARY KEY, items json, lastJoin TEXT, lastLeave TEXT)");
        enderInvSql = new Sql(URL,DATABASE_NAME,USER,PASS,"enderInv","(uuid VARCHAR(40) NOT NULL PRIMARY KEY, items json, lastJoin TEXT, lastLeave TEXT)");
    }

}
