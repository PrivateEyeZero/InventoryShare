package silverassist.inventoryshare;

import com.google.gson.JsonArray;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.json.JSONObject;


import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Util {
    public static final String PREFIX = "§b§l[§e§lInvShare§b§l]";

    public static void sendPrefixMessage(CommandSender sender, String msg){sender.sendMessage(PREFIX+"§r"+msg);}
    public static void sendPrefixMessage(Player p, String msg){
        p.sendMessage(PREFIX+"§r"+msg);
    }

    public static void broadcast(String msg){
        InventoryShare.getInstance().getServer().broadcastMessage(PREFIX+"§r"+msg);
    }

    public static String encodeItemToJson(ItemStack[] items){
        JSONObject obj = new JSONObject();
        for(int i = 0;i<items.length;i++)obj.put(String.valueOf(i),encodeItem(items[i]));
        return obj.toString();
    }

    public static ItemStack[] decodeItemFromJson(String json){
        JSONObject obj = new JSONObject(json);
        ItemStack[] items = new ItemStack[obj.length()];
        for(int i = 0;i<items.length;i++)items[i] = decodeItem(obj.getString(String.valueOf(i)));
        return items;
    }


    public static String encodeItem(ItemStack itemStack) {
        YamlConfiguration config = new YamlConfiguration();
        config.set("i", itemStack);
        return Base64.getEncoder().encodeToString(config.saveToString().getBytes(StandardCharsets.UTF_8));
    }

    public static ItemStack decodeItem(String string) {
        if(string.equals(""))return null;
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.loadFromString(new String(Base64.getDecoder().decode(string), StandardCharsets.UTF_8));
        } catch (IllegalArgumentException | InvalidConfigurationException e) {
            e.printStackTrace();
            return null;
        }
        return config.getItemStack("i", null);
    }

    public static void playerKick(Player p,String msg){
        Bukkit.getScheduler().runTask(InventoryShare.getInstance(), () -> {
            if(!p.isOnline())return;
            p.kickPlayer(msg);
        });
    }
}
