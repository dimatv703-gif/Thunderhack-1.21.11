package thunder.hack.injection.accesors;

import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityVelocityUpdateS2CPacket.class)
public interface ISPacketEntityVelocity {
    @Accessor("velocity")
    Vec3d getPacketVelocity();

    @Mutable
    @Accessor("velocity")
    void setVelocity(Vec3d velocity);

    default void setMotionX(int x) {
        Vec3d v = getPacketVelocity();
        setVelocity(new Vec3d(x, v.y, v.z));
    }

    default void setMotionY(int y) {
        Vec3d v = getPacketVelocity();
        setVelocity(new Vec3d(v.x, y, v.z));
    }

    default void setMotionZ(int z) {
        Vec3d v = getPacketVelocity();
        setVelocity(new Vec3d(v.x, v.y, z));
    }
}
