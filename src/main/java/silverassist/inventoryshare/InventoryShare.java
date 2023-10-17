package silverassist.inventoryshare;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import silverassist.inventoryshare.mysql.Manager;

import java.net.InetAddress;
import java.net.UnknownHostException;

public final class InventoryShare extends JavaPlugin {
    private static JavaPlugin plugin = null;
    private static Manager sqlManager = null;
    private static String serverName = null;

    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
        this.saveDefaultConfig();
        FileConfiguration config = this.getConfig();
        sqlManager = new Manager(
                config.getString("database.url"),
                config.getString("database.name"),
                config.getString("database.user"),
                config.getString("database.pass")
        );
        serverName = config.getString("server.name",getServer().getIp()+":"+getServer().getPort());

        new Command();
    }

    public static JavaPlugin getInstance(){return plugin;}
    public static Manager getSqlManager(){return sqlManager;}

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
