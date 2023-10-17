package silverassist.inventoryshare.mysql;

public class SqlManager {
    public static final String PLAYER_INV_TABLE_NAME = "playerInv";
    public static final String ENDER_INV_TABLE_NAME = "enderInv";

    private final String URL;
    private final String DATABASE_NAME;
    private final String USER;
    private final String PASS;

    private Sql playerInvSql = null;
    private Sql enderInvSql = null;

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

    public Sql getPlayerInvSql(){return playerInvSql;}
    public Sql getEnderInvSql(){return enderInvSql;}

    public void setup() {
        playerInvSql = new Sql(URL,DATABASE_NAME,USER,PASS,PLAYER_INV_TABLE_NAME,"(uuid VARCHAR(40) NOT NULL PRIMARY KEY, items json, lastJoin TEXT, lastLeave TEXT)");
        enderInvSql = new Sql(URL,DATABASE_NAME,USER,PASS,ENDER_INV_TABLE_NAME,"(uuid VARCHAR(40) NOT NULL PRIMARY KEY, items json, lastJoin TEXT, lastLeave TEXT)");
    }

}
