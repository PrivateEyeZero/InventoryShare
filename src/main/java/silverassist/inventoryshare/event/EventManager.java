package silverassist.inventoryshare.event;

import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import silverassist.inventoryshare.InventoryShare;

import java.util.HashSet;

public class EventManager {
    private final JavaPlugin plugin;

    final HashSet<Player> errorPlayer = new HashSet<>();

    public EventManager(){
        plugin = InventoryShare.getInstance();
    }


    public void registerAll(){
        plugin.getServer().getPluginManager().registerEvents(new Join(this),plugin);
        plugin.getServer().getPluginManager().registerEvents(new Quit(this),plugin);
        plugin.getServer().getPluginManager().registerEvents(new EnderChestClose(this),plugin);
    }

    public void register(Listener listener){
        plugin.getServer().getPluginManager().registerEvents(listener,plugin);
    }
}
