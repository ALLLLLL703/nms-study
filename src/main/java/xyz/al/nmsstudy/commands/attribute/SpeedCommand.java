package xyz.al.nmsstudy.commands.attribute;

import net.md_5.bungee.api.ChatColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class SpeedCommand implements CommandExecutor {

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
    if (args.length != 1) {
      return false;
    }

    double multipler;

    try {
      multipler = Double.parseDouble(args[0]);
    } catch (NumberFormatException e) {
      player.sendMessage(ChatColor.RED + "请输入有效数字");
      return true;
    }

    ServerPlayer nmsPlayer = ((CraftPlayer) player).getHandle();
    nmsPlayer.setGlowingTag(true);

    var speedAttribut = nmsPlayer.getAttribute(Attributes.MOVEMENT_SPEED);

    if (speedAttribut == null) {
      player.sendMessage(ChatColor.RED + "无法获取速度属性");
      return true;
    }
    speedAttribut.setBaseValue(speedAttribut.getBaseValue() * multipler);
    player.sendMessage(ChatColor.GREEN + "你的速度已经设置为" + multipler + "倍!");
    player.sendMessage(ChatColor.GREEN + "当前速度值: " + speedAttribut.getBaseValue());

    return true;
  }
}
