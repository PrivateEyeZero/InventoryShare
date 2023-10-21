package silverassist.inventoryshare;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import silverassist.inventoryshare.mysql.SqlUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.stream.Collectors;

public class Command implements CommandExecutor {
    private final JavaPlugin plugin;
    public Command(){
        plugin = InventoryShare.getInstance();
        PluginCommand command = plugin.getCommand("invshare");
        command.setExecutor(this);
        command.setTabCompleter(new Tab());
    }


    @Override
    public boolean onCommand(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
        if(!sender.isOp())return true;

        if(args.length==0)sendHelp(sender);

        switch (args[0]){
            case "save" ->{
                if(args.length==1){
                    Util.sendPrefixMessage(sender,"§cプレイヤー名を指定してください");
                    return true;
                }
                Player targetPlayer = Bukkit.getPlayer(args[1]);
                if(targetPlayer==null){
                    Util.sendPrefixMessage(sender,"§c指定したプレイヤが見つかりませんでした");
                    return true;
                }
                Util.sendPrefixMessage(sender,"§e処理を開始します");
                Bukkit.getScheduler().runTaskAsynchronously(plugin,()->{
                    Connection con = InventoryShare.getSqlManager().getSql().open();
                    Statement st;
                    try {
                        st = con.createStatement();
                    } catch (SQLException e) {
                        e.printStackTrace();
                        Util.sendPrefixMessage(sender,"§c予期せぬエラーにより失敗しました。コンソールを確認してください");
                        return;
                    }
                    boolean res = SqlUtil.savePlayerInv(st,targetPlayer,targetPlayer.getInventory().getContents());
                    Util.sendPrefixMessage(sender,res ? "§a処理を完了しました" : "§c処理に失敗しました");
                });
            }

            case "saveall" ->{
                Util.sendPrefixMessage(sender,"§e処理を開始します");
                Connection con = InventoryShare.getSqlManager().getSql().open();
                Statement st;
                try {
                    st = con.createStatement();
                } catch (SQLException e) {
                    e.printStackTrace();
                    Util.sendPrefixMessage(sender,"§c予期せぬエラーにより失敗しました。コンソールを確認してください");
                    return true;
                }
                Bukkit.getScheduler().runTaskAsynchronously(plugin,()->{
                    SqlUtil.saveAllPlayerInv(st);
                    Util.sendPrefixMessage(sender,"§a処理を完了しました");
                });

            }
            default ->sendHelp(sender);
        }

        return true;
    }

    private void sendHelp(CommandSender sender){
        Util.sendPrefixMessage(sender,"§a/invshare save <player>");
        Util.sendPrefixMessage(sender,"§d┗指定したプレイヤのインベントリを保存");
        Util.sendPrefixMessage(sender,"§a/invshare saveall");
        Util.sendPrefixMessage(sender, "§d┗全てのプレイヤーのインベントリを保存");
    }

    private class Tab implements TabCompleter{

        @Override
        public List<String> onTabComplete(CommandSender sender, org.bukkit.command.Command command, String label, String[] args) {
            return switch (args.length){
                case 1-> List.of("save","saveall").stream().filter(e->e.matches("^"+args[0]+".*$")).collect(Collectors.toList());

                case 2-> switch (args[0]) {
                    case "save" -> Bukkit.getOnlinePlayers().stream()
                            .map(e -> e.getName())
                            .filter(e -> e.matches("^" + args[1] + ".*$"))
                            .collect(Collectors.toList());
                    default -> List.of("");
                };

                default -> List.of("");
            };
        }
    }
}
