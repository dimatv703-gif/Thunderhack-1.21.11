package thunder.hack.features.hud.impl;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import thunder.hack.features.hud.HudElement;
import thunder.hack.gui.font.Texture;
import thunder.hack.setting.Setting;
import thunder.hack.utility.render.Render2DEngine;
import thunder.hack.utility.render.TextureStorage;
import thunder.hack.utility.render.animation.AnimationUtility;

import java.awt.*;

public class CandleHud extends HudElement {
    public CandleHud() { super("Candle", 10, 100); }

    private final Setting<Integer> scale = new Setting<>("Scale", 25, 15, 100);
    private final Setting<For> mode = new Setting<>("For", For.Win);
    private float xAnim, yAnim, prevPitch;

    @Override
    public void onRender2D(DrawContext context) {
        super.onRender2D(context);
        if (mc.player == null) return;
        float yDelta = mc.player.lastYaw - mc.player.getHeadYaw();
        if (yDelta > 0) xAnim = AnimationUtility.fast(xAnim, -15, 10);
        else if (yDelta < 0) xAnim = AnimationUtility.fast(xAnim, 35, 10);
        else xAnim = AnimationUtility.fast(xAnim, 10, 10);
        float pDelta = prevPitch - mc.player.getPitch();
        if (pDelta > 0) yAnim = AnimationUtility.fast(yAnim, -15, 10);
        else if (pDelta < 0) yAnim = AnimationUtility.fast(yAnim, 35, 10);
        else yAnim = AnimationUtility.fast(yAnim, 10, 10);
        prevPitch = mc.player.getPitch();

        float factor = scale.getValue() / 100f;
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(getPosX(), getPosY());
        context.getMatrices().scale(factor, factor);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, TextureStorage.candle, 0, -5, 0, 0, 102, 529, 102, 529);
        context.getMatrices().popMatrix();

        MatrixStack matrices = Render2DEngine.from2D(context.getMatrices());
        drawFire(matrices, getPosX() + (55 - xAnim) * factor, getPosY() + (10 - yAnim) * factor, 7 * factor, 7 * factor, new Color(0xFA460F));
        drawFire(matrices, getPosX() + (45 - xAnim / 2f) * factor, getPosY() + (15 - yAnim / 2f) * factor, 15 * factor, 15 * factor, new Color(0xFF8F1E));
        drawFire(matrices, getPosX() + (41 - xAnim / 3f) * factor, getPosY() + (27 - yAnim / 3f) * factor, 20 * factor, 20 * factor, new Color(0xFCC352));
        drawFire(matrices, getPosX() + (40 - xAnim / 4f) * factor, getPosY() + (45 - yAnim / 4f) * factor, 25 * factor, 25 * factor, new Color(0xFCD087));
        setBounds(getPosX(), getPosY(), 102 * factor, 529 * factor);
    }

    private void drawFire(MatrixStack matrices, float x, float y, float width, float height, Color color) {
        float sizeX = width + 14, sizeY = height + 14;
        Render2DEngine.renderTexture(matrices, new Texture(TextureStorage.firefly), x - 7, y - 7, sizeX, sizeY, 0, 0, sizeX, sizeY, sizeX, sizeY);
    }

    private enum For { Luck, Win, LowPing, AntiKick }
}
