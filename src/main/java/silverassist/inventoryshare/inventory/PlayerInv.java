package silverassist.inventoryshare.inventory;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class PlayerInv {
    public static final int INVENTORY_SIZE = 36;

    public static ItemStack[] getItems(Player p){
        Inventory inv = p.getInventory();
        ItemStack[] items = new ItemStack[INVENTORY_SIZE];
        for(int i = 0;i<INVENTORY_SIZE;i++)items[i] = inv.getItem(i);
        return items;
    }

    public static boolean reflect(Player p,ItemStack[] items){
        if(!p.isOnline() || items.length!=INVENTORY_SIZE)return false;
        Inventory inv = p.getInventory();
        for(int i = 0;i<INVENTORY_SIZE;i++)inv.setItem(i,items[i]);
        return true;
    }
}
