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
    @EventHandler
    public void onQuit(PlayerQuitEvent e){
        Bukkit.getScheduler().runTaskAsynchronously(InventoryShare.getInstance(),()->{
            Sql playerInv = InventoryShare.getSqlManager().getPlayerInvSql();
            Connection con = playerInv.open();
            Statement st;
            try {
                st = con.createStatement();
                Player p = e.getPlayer();
                SqlUtil.savePlayerInv(st,p, PlayerInv.getItems(p));
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

    }
}
