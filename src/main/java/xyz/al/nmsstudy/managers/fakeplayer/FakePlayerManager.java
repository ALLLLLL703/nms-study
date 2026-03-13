package xyz.al.nmsstudy.managers.fakeplayer;

import com.mojang.authlib.GameProfile;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.embedded.EmbeddedChannel;
import java.net.InetSocketAddress;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.md_5.bungee.api.ChatColor;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.GameType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Player;

public class FakePlayerManager {
  private static final Map<String, ServerPlayer> fakeplayers = new HashMap<>();

  public void CreateServerPlayer(Player creator, String name) {

    if (fakeplayers.containsKey(name)
        || Bukkit.getOnlinePlayers().stream().anyMatch(p -> p.getName().equals(name))) {
      creator.sendMessage(ChatColor.RED + "Player already exists");
      return;
    }
    Location loc = creator.getLocation();

    var craftServer = (CraftServer) Bukkit.getServer();
    var level = ((CraftWorld) loc.getWorld()).getHandle();

    UUID npcUuid = UUID.randomUUID();
    GameProfile gameProfile = new GameProfile(npcUuid, name);

    ServerPlayer fakePlayer =
        new ServerPlayer(
            craftServer.getServer(), level, gameProfile, ClientInformation.createDefault());

    Channel fakeChannel = createFakeChannel();

    Connection fakeConnection = new Connection(PacketFlow.SERVERBOUND);

    ServerGamePacketListenerImpl fakeListener =
        new ServerGamePacketListenerImpl(
            craftServer.getServer(),
            fakeConnection,
            fakePlayer,
            CommonListenerCookie.createInitial(gameProfile, false));

    fakePlayer.connection = fakeListener;

    try {
      var channelField = Connection.class.getDeclaredField("channel");
      channelField.setAccessible(true);
      channelField.set(fakeConnection, fakeChannel);

      var addressField = Connection.class.getDeclaredField("address");
      addressField.setAccessible(true);
      addressField.set(fakeConnection, new InetSocketAddress("127.0.0.1", 0));
    } catch (Exception e) {
      creator.sendMessage(ChatColor.RED + "failed on create fakePlayer" + e.getMessage());
      e.printStackTrace();
      return;
    }

    craftServer
        .getServer()
        .getPlayerList()
        .placeNewPlayer(
            fakeConnection, fakePlayer, CommonListenerCookie.createInitial(gameProfile, false));
    // level.addFreshEntity(fakePlayer);
    fakeplayers.put(name, fakePlayer);
    fakePlayer.setGameMode(GameType.SURVIVAL);
    fakePlayer.invulnerableTime = 0;
    fakePlayer.setInvulnerable(false);
    fakePlayer.setHealth(20.0f);
    fakePlayer.noPhysics = false;
    fakePlayer.setPos(loc.getX(), loc.getY(), loc.getZ());
    fakePlayer.setYRot(loc.getYaw());
    fakePlayer.setXRot(loc.getPitch());
  }

  public void removeServerPlayer(String name) {

    ServerPlayer fakePlayer = fakeplayers.remove(name);

    if (fakePlayer != null) {
      fakePlayer.remove(RemovalReason.DISCARDED);

      ((CraftServer) Bukkit.getServer()).getServer().getPlayerList().remove(fakePlayer);
    }
  }

  public void removeAll() {
    for (var fakePlayer : fakeplayers.values()) {

      if (fakePlayer != null) {
        fakePlayer.remove(RemovalReason.DISCARDED);

        ((CraftServer) Bukkit.getServer()).getServer().getPlayerList().remove(fakePlayer);
      }
    }
    fakeplayers.clear();
  }

  public void listAll(Player player) {
    player.sendMessage(ChatColor.GOLD + "All fakeplayer manage by al_fakeplayer:");
    for (var entry : fakeplayers.entrySet()) {

      String name = entry.getKey();
      player.sendMessage(ChatColor.AQUA + name);
    }
  }

  public Set<String> getAllFakePlayerName() {
    return fakeplayers.keySet();
  }

  private Channel createFakeChannel() {
    return new EmbeddedChannel(
        // 添加一个空的 handler，名字叫 "encoder"
        new ChannelInboundHandlerAdapter() {
          @Override
          public void channelRead(ChannelHandlerContext ctx, Object msg) {
            // 吞掉所有数据包，不做任何处理
          }
        }) {

      @Override
      public boolean isActive() {
        return true; // 假装一直活跃
      }

      @Override
      public boolean isOpen() {
        return true; // 假装一直打开
      }
    };
  }
}
