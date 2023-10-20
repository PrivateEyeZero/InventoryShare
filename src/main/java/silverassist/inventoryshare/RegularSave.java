package silverassist.inventoryshare;

import org.bukkit.Bukkit;
import silverassist.inventoryshare.mysql.Sql;
import silverassist.inventoryshare.mysql.SqlUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class RegularSave {
    private final int SPAN;
    public RegularSave(int span){
        this.SPAN = span;
    }

    public void run(){
        Bukkit.getScheduler().runTaskTimerAsynchronously(InventoryShare.getInstance(),()->{
            Util.broadcast("インベントリの定期保存開始");
            Sql playerInv = InventoryShare.getSqlManager().getSql();
            Connection con = playerInv.open();
            Statement st = null;
            try {
                st = con.createStatement();
            } catch (SQLException e) {
                e.printStackTrace();
            }
            SqlUtil.saveAllPlayerInv(st);
            Util.broadcast("インベントリの定期保存完了");
        },0,20*SPAN);
    }
}
