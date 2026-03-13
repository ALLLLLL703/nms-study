package xyz.al.nmsstudy.commands;

import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ChatColor;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class CustomTitleCommand implements CommandExecutor {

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

    ServerPlayer nmsPlayer = ((CraftPlayer) player).getHandle();
    Component titleText = Component.text("§6§l欢迎来到 NMS 世界！");

    ClientboundSetTitleTextPacket packet =
        new ClientboundSetTitleTextPacket(PaperAdventure.asVanilla(titleText));

    nmsPlayer.connection.send(packet);

    return true;
  }
}
