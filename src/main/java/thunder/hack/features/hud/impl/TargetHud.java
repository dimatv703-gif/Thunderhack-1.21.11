package thunder.hack.features.hud.impl;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import thunder.hack.features.hud.HudElement;
import thunder.hack.features.modules.client.HudEditor;
import thunder.hack.features.modules.combat.Aura;
import thunder.hack.features.modules.combat.AutoAnchor;
import thunder.hack.features.modules.combat.AutoCrystal;
import thunder.hack.gui.font.FontRenderers;
import thunder.hack.gui.hud.HudEditorGui;
import thunder.hack.setting.Setting;
import thunder.hack.utility.render.Render2DEngine;

import java.awt.*;

public class TargetHud extends HudElement {
    private final Setting<Boolean> showArmor = new Setting<>("Armor", true);
    private final Setting<Boolean> showHeldItem = new Setting<>("HeldItem", true);
    private final Setting<Boolean> showAbsorption = new Setting<>("Absorption", true);
    private LivingEntity target;

    public TargetHud() {
        super("TargetHud", 150, 52);
    }

    private void updateTarget() {
        if (AutoCrystal.target != null && !AutoCrystal.target.isDead()) target = AutoCrystal.target;
        else if (Aura.target instanceof LivingEntity living && !living.isDead()) target = living;
        else if (AutoAnchor.target != null && !AutoAnchor.target.isDead()) target = AutoAnchor.target;
        else if (mc.currentScreen instanceof ChatScreen || mc.currentScreen instanceof HudEditorGui) target = mc.player;
        else target = null;
    }

    @Override
    public void onRender2D(DrawContext context) {
        super.onRender2D(context);
        updateTarget();
        if (target == null) return;

        MatrixStack matrices = Render2DEngine.from2D(context.getMatrices());
        float x = getPosX(), y = getPosY();
        float width = 166, height = 58;
        Render2DEngine.drawHudBase(matrices, x, y, width, height, HudEditor.hudRound.getValue());

        String name = target.getName().getString();
        float health = MathHelper.clamp(target.getHealth(), 0, target.getMaxHealth());
        float absorption = showAbsorption.getValue() ? target.getAbsorptionAmount() : 0;
        float maxHealth = Math.max(1, target.getMaxHealth());
        float barWidth = 104;
        Color accent = HudEditor.getColor(0);
        Color background = new Color(0x66000000, true);

        FontRenderers.sf_bold.drawString(matrices, name, x + 7, y + 7, HudEditor.textColor.getValue().getColor());
        String hp = String.format("%.1f", health) + (absorption > 0 ? " +" + String.format("%.1f", absorption) : "");
        FontRenderers.sf_bold_mini.drawString(matrices, hp, x + 7, y + 20, HudEditor.textColor.getValue().getColor());

        Render2DEngine.drawRect(matrices, x + 7, y + 33, barWidth, 6, 3, 1f, background, background, background, background);
        float fill = barWidth * MathHelper.clamp(health / maxHealth, 0, 1);
        if (fill > 0) Render2DEngine.drawRect(matrices, x + 7, y + 33, fill, 6, 3, 1f, accent, accent.brighter(), accent, accent.brighter());
        if (absorption > 0) {
            float extra = barWidth * MathHelper.clamp(absorption / maxHealth, 0, 1);
            Render2DEngine.drawRect(matrices, x + 7 + fill, y + 33, Math.min(extra, barWidth - fill), 6, 2, 0.9f, new Color(0xFFFFC84A, true), new Color(0xFFFFE08A, true), new Color(0xFFFFC84A, true), new Color(0xFFFFE08A, true));
        }

        if (showHeldItem.getValue()) context.drawItem(target.getMainHandStack(), (int) (x + 119), (int) (y + 6));
        if (showArmor.getValue()) {
            ItemStack[] armor = new ItemStack[] {
                    target.getEquippedStack(EquipmentSlot.HEAD),
                    target.getEquippedStack(EquipmentSlot.CHEST),
                    target.getEquippedStack(EquipmentSlot.LEGS),
                    target.getEquippedStack(EquipmentSlot.FEET)
            };
            for (int i = 0; i < armor.length; i++) {
                if (!armor[i].isEmpty()) context.drawItem(armor[i], (int) (x + 116 + i * 12), (int) (y + 34));
            }
        }
        setBounds(x, y, width, height);
    }
}
