package thunder.hack.injection.accesors;

import net.minecraft.entity.EntityPosition;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlayerPositionLookS2CPacket.class)
public interface IPlayerPositionLookS2CPacket {
    @Accessor("change")
    EntityPosition getChange();

    @Mutable
    @Accessor("change")
    void setChange(EntityPosition change);

    default void setYaw(float yaw) {
        EntityPosition change = getChange();
        setChange(change.withRotation(yaw, change.pitch()));
    }

    default void setPitch(float pitch) {
        EntityPosition change = getChange();
        setChange(change.withRotation(change.yaw(), pitch));
    }
}
