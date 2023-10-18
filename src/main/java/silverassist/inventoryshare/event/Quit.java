package silverassist.inventoryshare.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import silverassist.inventoryshare.InventoryShare;
import silverassist.inventoryshare.inventory.PlayerInv;
import silverassist.inventoryshare.mysql.Sql;
import silverassist.inventoryshare.mysql.SqlUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class Quit implements Listener {
    private final EventManager manager;

    public Quit(EventManager manager){
        this.manager = manager;
    }
    @EventHandler
    public void onQuit(PlayerQuitEvent e){
        Player p = e.getPlayer();
        if(manager.errorPlayer.contains(p))return;
        Bukkit.getScheduler().runTaskAsynchronously(InventoryShare.getInstance(),()->{
            Sql playerInv = InventoryShare.getSqlManager().getPlayerInvSql();
            Connection con = playerInv.open();
            Statement st;
            try {
                st = con.createStatement();
                SqlUtil.savePlayerInv(st,p, PlayerInv.getItems(p));
                SqlUtil.registerLeaveTime(st,p);
                st.close();
                con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

    }
}
