package silverassist.inventoryshare;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import silverassist.inventoryshare.event.EventManager;
import silverassist.inventoryshare.inventory.PlayerInv;
import silverassist.inventoryshare.mysql.Sql;
import silverassist.inventoryshare.mysql.SqlManager;
import silverassist.inventoryshare.mysql.SqlUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class InventoryShare extends JavaPlugin {
    private static JavaPlugin plugin = null;
    private static SqlManager sqlManager = null;
    private static String serverName = null;

    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
        this.saveDefaultConfig();
        FileConfiguration config = this.getConfig();
        sqlManager = new SqlManager(
                config.getString("database.url"),
                config.getString("database.name"),
                config.getString("database.user"),
                config.getString("database.pass")
        );
        serverName = config.getString("server.name",getServer().getIp()+":"+getServer().getPort());

        new Command();

        new EventManager().registerAll();
    }

    public static JavaPlugin getInstance(){return plugin;}
    public static SqlManager getSqlManager(){return sqlManager;}
    public static String getServerName(){return serverName;}

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        Sql playerInv = InventoryShare.getSqlManager().getPlayerInvSql();
        Connection con = playerInv.open();
        Statement st = null;
        try {
            st = con.createStatement();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        Statement finalSt = st;
        Bukkit.getOnlinePlayers().forEach(p->{
            try {
                SqlUtil.savePlayerInv(finalSt,p, PlayerInv.getItems(p));
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });
    }
}
