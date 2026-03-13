package xyz.al.nmsstudy.commands.fakeplayer;

import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import xyz.al.nmsstudy.NmsStudyPlugin;

public class FakePlayerCompleter implements TabCompleter {
  private final NmsStudyPlugin plugin;

  public FakePlayerCompleter(NmsStudyPlugin plugin) {
    this.plugin = plugin;
  }

  @Override
  public @Nullable List<String> onTabComplete(
      @NotNull CommandSender sender,
      @NotNull Command command,
      @NotNull String label,
      @NotNull String @NotNull [] args) {
    if (args.length == 1) {

      return List.of("add", "list", "remove").stream().filter(s -> s.startsWith(args[0])).toList();
    }

    if (args.length == 2) {
      switch (args[0]) {
        case "remove":
          return plugin.getFakePlayerManager().getAllFakePlayerName().stream()
              .filter(s -> s.startsWith(args[1]))
              .toList();
        default:
      }
    }

    return List.of();
  }
}
