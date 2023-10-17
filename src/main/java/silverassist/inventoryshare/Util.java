package silverassist.inventoryshare;

import com.google.gson.JsonArray;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.json.JSONObject;


import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Util {
    public static String encodeItemToJson(ItemStack[] items){
        JSONObject obj = new JSONObject();
        for(int i = 0;i<items.length;i++)obj.put(String.valueOf(i),encodeItem(items[i]));
        return obj.toString();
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
}
