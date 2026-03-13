package xyz.al.nmsstudy.commands.fakeplayer;

import net.md_5.bungee.api.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import xyz.al.nmsstudy.NmsStudyPlugin;

public class FakePlayerCommand implements CommandExecutor {
  private final NmsStudyPlugin plugin;

  public FakePlayerCommand(NmsStudyPlugin plugin) {
    this.plugin = plugin;
  }

  @Override
  public boolean onCommand(
      @NotNull CommandSender sender,
      @NotNull Command command,
      @NotNull String label,
      @NotNull String @NotNull [] args) {

    if (!(sender instanceof Player player)) {
      sender.sendMessage(ChatColor.RED + "Only player could use this command");
      return true;
    }

    if (args.length < 1) {
      sendHelpMessage(player);
    }

    String action = args[0].toLowerCase();

    switch (action) {
      case "add":
        {
          String npcName = args[1];
          plugin.getFakePlayerManager().CreateServerPlayer(player, npcName);

          player.sendMessage(ChatColor.GREEN + "Successfully add fakeplayer");
          break;
        }

      case "list":
        {
          plugin.getFakePlayerManager().listAll(player);
          break;
        }
      case "remove":
        {
          String npcName = args[1];

          plugin.getFakePlayerManager().removeServerPlayer(npcName);
          player.sendMessage(ChatColor.DARK_GREEN + "successfully removee " + npcName + "!");
          break;
        }
      default:
    }

    return true;
  }

  private static void sendHelpMessage(Player player) {
    player.sendMessage(ChatColor.YELLOW + "==================");
    player.sendMessage(ChatColor.YELLOW + "plz using");
    player.sendMessage(ChatColor.YELLOW + "/al_fakeplayer add <name>");
    player.sendMessage(ChatColor.YELLOW + "/al_fakeplayer remove <name>");
    player.sendMessage(ChatColor.YELLOW + "/al_fakeplayer list");
    player.sendMessage(ChatColor.YELLOW + "==================");
  }
}
