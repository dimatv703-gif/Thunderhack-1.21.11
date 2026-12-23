package thunder.hack.injection;

import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import thunder.hack.core.manager.client.ModuleManager;
import thunder.hack.utility.render.Render3DEngine;

@Mixin(HeldItemRenderer.class)
public abstract class MixinHeldItemRenderer {
    @ModifyArgs(
            method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"))
    private void thunderhack$applyAnimations(Args args) {
        if (!ModuleManager.animations.shouldAnimate()) return;
        LivingEntity entity = (LivingEntity) args.get(0);
        ItemStack stack = (ItemStack) args.get(1);
        ItemDisplayContext context = (ItemDisplayContext) args.get(2);
        MatrixStack matrices = (MatrixStack) args.get(3);
        ModuleManager.animations.applyCustomTransform(entity, stack, context, matrices, Render3DEngine.getTickDelta());
    }
}
