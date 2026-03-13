package xyz.al.nmsstudy.commands;

import net.md_5.bungee.api.ChatColor;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PingCommand implements CommandExecutor {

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

    CraftPlayer craftPlayer = (CraftPlayer) player;

    ServerPlayer nmsPlayer = craftPlayer.getHandle();

    int ping = nmsPlayer.connection.latency();
    player.sendMessage(
        ChatColor.AQUA + " your ping is " + ChatColor.YELLOW + ping + ChatColor.AQUA + " ms");
    return true;
  }
}
