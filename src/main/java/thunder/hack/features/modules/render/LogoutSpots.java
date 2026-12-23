package thunder.hack.features.modules.render;

import meteordevelopment.orbit.EventHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRemoveS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector4d;
import thunder.hack.events.impl.PacketEvent;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.features.modules.Module;
import thunder.hack.features.modules.misc.FakePlayer;
import thunder.hack.setting.Setting;
import thunder.hack.setting.impl.ColorSetting;
import thunder.hack.utility.render.Render2DEngine;
import thunder.hack.utility.render.Render3DEngine;

import java.awt.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class LogoutSpots extends Module {
    public LogoutSpots() {
        super("LogoutSpots", Category.RENDER);
    }

    private final Setting<RenderMode> renderMode = new Setting<>("RenderMode", RenderMode.TexturedChams);
    private final Setting<ColorSetting> color = new Setting<>("Color", new ColorSetting(0x8800FF00));
    private final Setting<Boolean> notifications = new Setting<>("Notifications", true);
    private final Setting<Boolean> ignoreBots = new Setting<>("IgnoreBots", true);

    private final Map<UUID, PlayerEntity> playerCache = new ConcurrentHashMap<>();
    private final Map<UUID, PlayerEntity> logoutCache = new ConcurrentHashMap<>();

    @EventHandler
    public void onPacketReceive(PacketEvent.Receive event) {
        if (event.getPacket() instanceof PlayerListS2CPacket packet
                && packet.getActions().contains(PlayerListS2CPacket.Action.ADD_PLAYER)) {
            for (PlayerListS2CPacket.Entry entry : packet.getPlayerAdditionEntries()) {
                UUID id = entry.profile().id();
                PlayerEntity player = logoutCache.remove(id);
                if (player != null && (!ignoreBots.getValue() || !isABot(player)) && notifications.getValue())
                    sendMessage(player.getName().getString() + " logged back at X: " + (int) player.getX()
                            + " Y: " + (int) player.getY() + " Z: " + (int) player.getZ());
            }
            playerCache.clear();
        }

        if (event.getPacket() instanceof PlayerRemoveS2CPacket packet) {
            for (UUID id : packet.profileIds) {
                PlayerEntity player = playerCache.get(id);
                if (player == null || (ignoreBots.getValue() && isABot(player))) continue;
                if (notifications.getValue())
                    sendMessage(player.getName().getString() + " logged out at X: " + (int) player.getX()
                            + " Y: " + (int) player.getY() + " Z: " + (int) player.getZ());
                logoutCache.putIfAbsent(id, player);
            }
            playerCache.clear();
        }
    }

    @Override
    public void onEnable() {
        playerCache.clear();
        logoutCache.clear();
    }

    @Override
    public void onUpdate() {
        for (PlayerEntity player : mc.world.getPlayers()) {
            if (player != null && player != mc.player)
                playerCache.put(player.getGameProfile().id(), player);
        }
    }

    public void onRender3D(net.minecraft.client.util.math.MatrixStack matrices) {
        for (PlayerEntity player : logoutCache.values()) {
            if (player == null) continue;
            // Box mode stays an outline; the two chams modes use a stronger double outline
            // until the 1.21.11 entity render-state API can accept detached player states.
            Render3DEngine.drawBoxOutline(player.getBoundingBox(), color.getValue().getColorObject(),
                    renderMode.is(RenderMode.Box) ? 1.5f : 2.5f);
        }
    }

    public void onRender2D(DrawContext context) {
        net.minecraft.client.util.math.MatrixStack matrices = Render2DEngine.from2D(context.getMatrices());
        for (PlayerEntity player : logoutCache.values()) {
            if (player == null) continue;
            Vec3d screen = Render3DEngine.worldSpaceToScreenSpace(player.getEntityPos().add(0, 2, 0));
            if (screen.z <= 0 || screen.z >= 1) continue;

            String label = player.getName().getString() + " " + String.format("%.1f", player.getHealth() + player.getAbsorptionAmount())
                    + " X: " + (int) player.getX() + " Z: " + (int) player.getZ();
            float width = FontRenderers.sf_bold.getStringWidth(label);
            float x = (float) screen.x - width / 2f;
            Render2DEngine.drawRect(matrices, x - 2, (float) screen.y - 13, width + 4, 11, new Color(0x99000001, true));
            FontRenderers.sf_bold.drawString(matrices, label, x, (float) screen.y - 10, -1);
        }
    }

    private boolean isABot(PlayerEntity entity) {
        return !entity.getUuid().equals(UUID.nameUUIDFromBytes(("OfflinePlayer:" + entity.getName().getString()).getBytes(StandardCharsets.UTF_8)))
                && entity instanceof OtherClientPlayerEntity
                && (FakePlayer.fakePlayer == null || entity.getId() != FakePlayer.fakePlayer.getId())
                && !entity.getName().getString().contains("-");
    }

    private enum RenderMode {
        Chams, TexturedChams, Box
    }
}
