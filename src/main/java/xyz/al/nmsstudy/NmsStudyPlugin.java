package xyz.al.nmsstudy;

import org.bukkit.plugin.java.JavaPlugin;
import xyz.al.nmsstudy.commands.CommandRegistry;
import xyz.al.nmsstudy.managers.fakeplayer.FakePlayerManager;

public class NmsStudyPlugin extends JavaPlugin {

  private FakePlayerManager fakePlayerManager;

  @Override
  public void onEnable() {
    this.fakePlayerManager = new FakePlayerManager();
    getLogger().info("NmsStudyPlugin enabled!");
    CommandRegistry.registerAllCommands(this);
  }

  @Override
  public void onDisable() {
    fakePlayerManager.removeAll();
    getLogger().info("NmsStudyPlugin disabled!");
  }

  public FakePlayerManager getFakePlayerManager() {
    return fakePlayerManager;
  }
}
