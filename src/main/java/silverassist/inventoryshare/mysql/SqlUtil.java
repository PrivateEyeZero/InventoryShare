package silverassist.inventoryshare.mysql;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import silverassist.inventoryshare.InventoryShare;
import silverassist.inventoryshare.Util;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

public class SqlUtil {
    public static boolean savePlayerInv(Statement st, Player p, ItemStack[] items){
        UUID uuid = p.getUniqueId();
        String itemsJson = Util.encodeItemToJson(items);
        try {
            record(st, p, itemsJson, "player");
            return st.executeUpdate(
                    "UPDATE " + SqlManager.PLAYER_INV_TABLE_NAME + " SET items='" + itemsJson + "' WHERE uuid='" + uuid + "';"
            ) == 1;
        }catch (SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    public static void saveAllPlayerInv(Statement st){saveAllPlayerInv(st,false);}
    public static void saveAllPlayerInv(Statement st, boolean recordLeaveTime){
        InventoryShare.getInstance().getServer().getOnlinePlayers().forEach(p->{
            try {
                SqlUtil.savePlayerInv(st,p, p.getInventory().getContents());
                if(recordLeaveTime)SqlUtil.registerLeaveTime(st,p);
            } catch (SQLException ex) {
                ex.printStackTrace();
                return;
            }
        });
    }

    public static String getPlayerInv(Statement st,Player p) throws SQLException {
        UUID uuid = p.getUniqueId();
        ResultSet rs = st.executeQuery("SELECT * FROM "+SqlManager.PLAYER_INV_TABLE_NAME+" WHERE uuid='"+uuid+"';");
        if(!rs.next())return null;
        return rs.getString("items");
    }

    public static boolean saveEnderInv(Statement st, Player p, ItemStack[] items) throws SQLException {
        UUID uuid = p.getUniqueId();
        String itemsJson = Util.encodeItemToJson(items);
        record(st,p,itemsJson,"enderchest");
        return st.executeUpdate(
                "INSERT INTO "+ SqlManager.ENDER_INV_TABLE_NAME+" (uuid, items) "+
                        "VALUES ('"+uuid+"', '"+itemsJson+"') "+
                        "ON DUPLICATE KEY UPDATE uuid='"+uuid+"', items='"+itemsJson+"';"
        )==1;
    }

    public static String getEnderInv(Statement st,Player p) throws SQLException{
        UUID uuid = p.getUniqueId();
        ResultSet rs = st.executeQuery("SELECT * FROM "+SqlManager.ENDER_INV_TABLE_NAME+" WHERE uuid='"+uuid+"';");
        if(!rs.next())return null;
        return rs.getString("items");
    }

    public static boolean registerJoinTime(Statement st,Player p) throws SQLException {
        UUID uuid = p.getUniqueId();
        String serverName = InventoryShare.getServerName();
        return st.executeUpdate(
                "INSERT INTO "+ SqlManager.PLAYER_INV_TABLE_NAME+" (uuid, items, lastJoin, lastLeave, lastServer) "+
                        "VALUES ('"+uuid+"', '{}', "+System.currentTimeMillis()+", -1, '"+serverName+"') "+
                        "ON DUPLICATE KEY UPDATE uuid='"+uuid+"', lastJoin="+System.currentTimeMillis()+", lastServer='"+serverName+"';"
        ) == 1;
    }

    public static boolean registerLeaveTime(Statement st,Player p) throws SQLException {
        UUID uuid = p.getUniqueId();
        return st.executeUpdate(
                "UPDATE "+ SqlManager.PLAYER_INV_TABLE_NAME+" SET lastLeave='"+System.currentTimeMillis()+"' WHERE uuid='"+uuid+"';"
        ) == 1;
    }

    public static Object[] check(Statement st,Player p) throws SQLException {
        UUID uuid = p.getUniqueId();
        ResultSet rs = st.executeQuery("SELECT * FROM "+SqlManager.PLAYER_INV_TABLE_NAME+" WHERE uuid='"+uuid+"';");
        if(!rs.next())return new Object[]{true,"unknown"};
        long lastJoin = rs.getLong("lastJoin");
        long lastLeave = rs.getLong("lastLeave");
        return lastJoin>lastLeave ?
                new Object[]{false,rs.getString("lastServer")} :
                new Object[]{true,"success"};
    }

    public static boolean record(Statement st,Player p,String itemJson,String invType) throws SQLException {
        UUID uuid = p.getUniqueId();
        return st.executeUpdate(
                "INSERT INTO "+SqlManager.LOG_TABLE_NAME+" (uuid, items, time, type) VALUES ('"+uuid+"', '"+itemJson+"', "+System.currentTimeMillis()+", '"+invType+"')"
        ) == 1;
    }
}
