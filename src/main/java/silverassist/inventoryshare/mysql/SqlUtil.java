package silverassist.inventoryshare.mysql;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import silverassist.inventoryshare.InventoryShare;
import silverassist.inventoryshare.Util;

import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

public class SqlUtil {
    public static boolean savePlayerInv(Statement st, Player p, ItemStack[] items) throws SQLException {
        UUID uuid = p.getUniqueId();
        String itemsJson = Util.encodeItemToJson(items);
        String serverName = InventoryShare.getServerName();
        System.err.println(itemsJson);
        return st.executeUpdate(
        "INSERT INTO "+ SqlManager.PLAYER_INV_TABLE_NAME+" (uuid, items, lastJoin, lastLeave) "+
            "VALUES ('"+uuid+"', '"+itemsJson+"', null, '"+serverName+"') "+
            "ON DUPLICATE KEY UPDATE uuid='"+uuid+"', items='"+itemsJson+"', lastLeave='"+serverName+"';"
        ) == 1;
    }
}
