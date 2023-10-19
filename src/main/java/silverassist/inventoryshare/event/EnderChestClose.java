package silverassist.inventoryshare.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import silverassist.inventoryshare.InventoryShare;
import silverassist.inventoryshare.mysql.SqlUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class EnderChestClose implements Listener {
    private final EventManager manager;

    public EnderChestClose(EventManager manager){
        this.manager = manager;
    }

    @EventHandler
    public void onClose(InventoryCloseEvent e){
        if(!e.getInventory().getType().equals(InventoryType.ENDER_CHEST))return;
        Player p = (Player) e.getPlayer();
        Inventory inv = p.getEnderChest();
        ItemStack[] items = inv.getContents();
        Bukkit.getScheduler().runTaskAsynchronously(InventoryShare.getInstance(),()->{
            Connection con = InventoryShare.getSqlManager().getSql().open();
            try {
                Statement st = con.createStatement();
                SqlUtil.saveEnderInv(st,p,items);
                st.close();
                con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });
    }
}
