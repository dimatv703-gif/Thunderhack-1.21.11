package thunder.hack.injection.accesors;

import net.minecraft.entity.EntityPosition;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerPositionLookS2CPacket.class)
public abstract class IPlayerPositionLookS2CPacket {
    @Accessor("change")
    public abstract EntityPosition getChange();

    @Mutable
    @Accessor("change")
    public abstract void setChange(EntityPosition change);

    public void setYaw(float yaw) {
        EntityPosition position = getChange();
        setChange(position.withRotation(yaw, position.pitch()));
    }

    public void setPitch(float pitch) {
        EntityPosition position = getChange();
        setChange(position.withRotation(position.yaw(), pitch));
    }
}