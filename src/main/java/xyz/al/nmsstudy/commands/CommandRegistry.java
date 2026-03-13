package xyz.al.nmsstudy.commands;

import xyz.al.nmsstudy.NmsStudyPlugin;
import xyz.al.nmsstudy.commands.attribute.SelectiveGlowCommand;
import xyz.al.nmsstudy.commands.attribute.SpeedCommand;
import xyz.al.nmsstudy.commands.fakeplayer.FakePlayerCommand;
import xyz.al.nmsstudy.commands.fakeplayer.FakePlayerCompleter;

public class CommandRegistry {

  public static void registerAllCommands(NmsStudyPlugin plugin) {
    plugin.getCommand("al_ping").setExecutor(new PingCommand());
    plugin.getCommand("al_nms_title").setExecutor(new CustomTitleCommand());
    plugin.getCommand("al_nms_speed").setExecutor(new SpeedCommand());
    plugin.getCommand("al_glow").setExecutor(new SelectiveGlowCommand());
    plugin.getCommand("al_fakeplayer").setExecutor(new FakePlayerCommand(plugin));
    plugin.getCommand("al_fakeplayer").setTabCompleter(new FakePlayerCompleter(plugin));
  }
}
