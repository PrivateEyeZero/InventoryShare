package silverassist.inventoryshare.event;

import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import silverassist.inventoryshare.InventoryShare;

public class EventManager {
    private final JavaPlugin plugin;
    public EventManager(){
        plugin = InventoryShare.getInstance();
    }

    public void registerAll(){
        plugin.getServer().getPluginManager().registerEvents(new Join(),plugin);
        plugin.getServer().getPluginManager().registerEvents(new Quit(),plugin);
    }

    public void register(Listener listener){
        plugin.getServer().getPluginManager().registerEvents(listener,plugin);
    }
}
