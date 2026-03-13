package xyz.al.nmsstudy.commands.attribute;

import java.util.List;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * 方案 1：通过实体元数据实现选择性发光
 *
 * <p>原理： 1. Minecraft 的每个实体都有"元数据"(Entity Data)，包含各种状态标志 2. 元数据索引 0 是一个字节，其中第 6 位（0x40）表示是否发光 3.
 * 通过发送 ClientboundSetEntityDataPacket 可以修改客户端看到的元数据
 *
 * <p>注意：这种方法的问题是其他插件或游戏逻辑可能会覆盖你的修改
 */
public class SelectiveGlowCommand implements CommandExecutor {

  // 实体元数据的索引 0：共享标志位（包括发光、着火、潜行等）
  private static final EntityDataAccessor<Byte> DATA_SHARED_FLAGS_ID =
      new EntityDataAccessor<>(0, EntityDataSerializers.BYTE);

  // 发光标志位的掩码
  private static final byte GLOWING_FLAG = 0x40;

  @Override
  public boolean onCommand(
      @NotNull CommandSender sender,
      @NotNull Command command,
      @NotNull String label,
      @NotNull String[] args) {

    if (!(sender instanceof Player viewer)) {
      sender.sendMessage("只有玩家可以使用此命令！");
      return true;
    }

    if (args.length < 1) {
      viewer.sendMessage("用法: /al_glow <目标玩家名>");
      return true;
    }

    // 获取目标玩家
    Player target = Bukkit.getPlayer(args[0]);
    if (target == null) {
      viewer.sendMessage("找不到玩家: " + args[0]);
      return true;
    }

    // 获取 NMS 对象
    ServerPlayer nmsTarget = ((CraftPlayer) target).getHandle();
    ServerPlayer nmsViewer = ((CraftPlayer) viewer).getHandle();

    // 获取目标玩家当前的元数据
    SynchedEntityData entityData = nmsTarget.getEntityData();
    byte currentFlags = entityData.get(DATA_SHARED_FLAGS_ID);

    // 添加发光标志（使用位运算）
    byte newFlags = (byte) (currentFlags | GLOWING_FLAG);

    // 创建一个临时的元数据列表（只包含发光标志）
    // 注意：我们不直接修改服务器的实体数据，只是发送给特定客户端
    List<SynchedEntityData.DataValue<?>> dataValues =
        List.of(SynchedEntityData.DataValue.create(DATA_SHARED_FLAGS_ID, newFlags));

    // 构造数据包
    ClientboundSetEntityDataPacket packet =
        new ClientboundSetEntityDataPacket(
            nmsTarget.getId(), // 目标实体的 ID
            dataValues // 要修改的元数据
            );

    // 只发送给观察者（viewer），不发送给其他人
    nmsViewer.connection.send(packet);

    viewer.sendMessage("现在只有你能看到 " + target.getName() + " 发光！");
    viewer.sendMessage("（其他玩家看不到）");

    return true;
  }
}
