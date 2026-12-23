package thunder.hack.injection.accesors;

import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerPositionLookS2CPacket.class)
public abstract class IPlayerPositionLookS2CPacket {
    @Mutable
    @Accessor("yaw")
    public abstract void setYaw(float yaw);

    @Mutable
    @Accessor("pitch")
    public abstract void setPitch(float pitch);
}