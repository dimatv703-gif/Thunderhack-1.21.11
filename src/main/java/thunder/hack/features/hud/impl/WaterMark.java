package thunder.hack.features.hud.impl;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Formatting;
import net.minecraft.client.util.math.MatrixStack;
import thunder.hack.core.Managers;
import thunder.hack.core.manager.client.ModuleManager;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.features.hud.HudElement;
import thunder.hack.features.modules.client.HudEditor;
import thunder.hack.features.modules.misc.NameProtect;
import thunder.hack.setting.Setting;
import thunder.hack.utility.render.Render2DEngine;

import java.awt.*;

public class WaterMark extends HudElement {
    public WaterMark() {
        super("WaterMark", 100, 25);
    }

    public static final Setting<Mode> mode = new Setting<>("Mode", Mode.Big);
    private final Setting<Boolean> ru = new Setting<>("RU", false);

    private enum Mode { Big, Small, Classic, BaltikaClient, Rifk }

    @Override
    public void onRender2D(DrawContext context) {
        super.onRender2D(context);
        MatrixStack matrices = Render2DEngine.from2D(context.getMatrices());
        String username = ModuleManager.nameProtect.isEnabled() ? NameProtect.getCustomName() : mc.getSession().getUsername();
        String server = mc.isInSingleplayer() ? "SinglePlayer" : (mc.getNetworkHandler() != null && mc.getNetworkHandler().getServerInfo() != null ? mc.getNetworkHandler().getServerInfo().address : "Menu");
        String prefix = ru.getValue() ? "ТандерХак" : "ThunderHack";
        String info = username + Formatting.DARK_GRAY + "  |  " + Formatting.RESET + Managers.SERVER.getPing() + " ms  |  " + server;

        float h = mode.getValue() == Mode.Big ? 28 : 16;
        float width = FontRenderers.sf_bold.getStringWidth(prefix + "  " + info) + 12;
        Render2DEngine.drawHudBase(matrices, getPosX(), getPosY(), width, h, HudEditor.hudRound.getValue());
        if (mode.getValue() == Mode.Big) {
            FontRenderers.thglitch.drawString(matrices, prefix.toUpperCase(), getPosX() + 6, getPosY() + 4, HudEditor.textColor.getValue().getColor());
            FontRenderers.sf_bold_mini.drawString(matrices, info, getPosX() + 6, getPosY() + 17, HudEditor.textColor.getValue().getColor());
        } else {
            FontRenderers.sf_bold.drawGradientString(matrices, prefix, getPosX() + 5, getPosY() + 4, 20);
            FontRenderers.sf_bold_mini.drawString(matrices, info, getPosX() + FontRenderers.sf_bold.getStringWidth(prefix) + 10, getPosY() + 5, HudEditor.textColor.getValue().getColor());
        }
        setBounds(getPosX(), getPosY(), width, h);
    }
}
