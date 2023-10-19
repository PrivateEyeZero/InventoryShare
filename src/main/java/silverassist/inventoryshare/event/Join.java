package silverassist.inventoryshare.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import silverassist.inventoryshare.InventoryShare;
import silverassist.inventoryshare.Util;
import silverassist.inventoryshare.mysql.SqlUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

import static silverassist.inventoryshare.Util.sendPrefixMessage;

public class Join implements Listener {
    private final EventManager manager;

    public Join(EventManager manager){
        this.manager = manager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e){
        Player p = e.getPlayer();
        sendPrefixMessage(p,"§c§lインベントリロード中です。インベントリを触らないでください");
        Bukkit.getScheduler().runTaskAsynchronously(InventoryShare.getInstance(),()->{
            Connection con = InventoryShare.getSqlManager().getSql().open();
            Statement st;
            Object[] checkRes;
            try {
                st = con.createStatement();
                checkRes = SqlUtil.check(st,p);
            } catch (SQLException ex) {
                ex.printStackTrace();
                Util.playerKick(p,"§c§lインベントリのロードに失敗しました。\n§e繰り返される場合は管理者にお伝えください");
                return;
            }

            //インベントリの反映
            if(!(boolean)checkRes[0]){  //保存が正常に行われていないことを検知した場合
                manager.errorPlayer.add(p);
                if(InventoryShare.getServerName().equals(checkRes[1])){  //最終サーバが今のサーバであれば今のインベントリ状況をセーブ
                    sendPrefixMessage(p,"§c最後にログアウトしたときのデータが正常に登録されていなかったため、修正を行います");
                    try {
                        SqlUtil.savePlayerInv(st,p,p.getInventory().getContents());
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                        Util.playerKick(p,"§c§lインベントリのロードに失敗しました。\n§e繰り返される場合は管理者にお伝えください");
                        return;
                    }
                    manager.errorPlayer.remove(p);
                }
                //最終サーバが現在のサーバでなければそのサーバにログインするように誘導
                else Util.playerKick(p,"§c§l最後にログアウトしたサーバで正常にインベントリが保存されませんでした。" +
                        "\n§d最後にログインしたサーバに再度ログインし直してください。" +
                        "\n§6§l§n他サーバに繰り返しログインを試みると、データが消失する場合があります" +
                        "\n\n§f最終ログイン：§e§l"+checkRes[1]);

            }else{  //前回の保存が正常に行われている場合
                manager.errorPlayer.remove(p);
                //アイテムデータをsqlより取得，ログイン情報を記録
                String itemsJson;
                try {
                    itemsJson=SqlUtil.getPlayerInv(st,p);
                    SqlUtil.registerJoinTime(st,p);
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    Util.playerKick(p,"§c§lインベントリのロードに失敗しました。\n§e繰り返される場合は管理者にお伝えください");
                    return;
                }

                //インベントリに反映
                if(itemsJson!=null){
                    ItemStack[] items = Util.decodeItemFromJson(itemsJson);
                    Inventory inv = p.getInventory();
                    for(int i = 0;i<36;i++)inv.setItem(i,items[i]);
                }
            }

            //エンダーチェストを反映
            try {
                con.close();
                con=InventoryShare.getSqlManager().getSql().open();
                st = con.createStatement();
                String itemJson = SqlUtil.getEnderInv(st,p);
                if(itemJson!=null) {
                    ItemStack[] items = Util.decodeItemFromJson(itemJson);
                    Inventory inv = p.getEnderChest();
                    for (int i = 0; i < 27; i++) inv.setItem(i, items[i]);
                }
                st.close();
                con.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
                Util.playerKick(p,"§c§lインベントリのロードに失敗しました。\n§e繰り返される場合は管理者にお伝えください");
                return;
            }

            sendPrefixMessage(p,"§a§l処理終了");
        });
    }

}
