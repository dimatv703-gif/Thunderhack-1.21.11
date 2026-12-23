package thunder.hack.injection.accesors;

import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@Mixin(ExplosionS2CPacket.class)
public abstract class IExplosionS2CPacket {
    @Mutable
    @Shadow
    @Final
    private Optional<Vec3d> playerKnockback;

    @Accessor("playerKnockback")
    public abstract Optional<Vec3d> getPlayerKnockback();

    @Mutable
    @Accessor("playerKnockback")
    public abstract void setPlayerKnockback(Optional<Vec3d> velocity);

    public void setMotionX(double x) {
        Vec3d v = getPlayerKnockback().orElse(Vec3d.ZERO);
        setPlayerKnockback(Optional.of(new Vec3d(x, v.y, v.z)));
    }

    public void setMotionY(double y) {
        Vec3d v = getPlayerKnockback().orElse(Vec3d.ZERO);
        setPlayerKnockback(Optional.of(new Vec3d(v.x, y, v.z)));
    }

    public void setMotionZ(double z) {
        Vec3d v = getPlayerKnockback().orElse(Vec3d.ZERO);
        setPlayerKnockback(Optional.of(new Vec3d(v.x, v.y, z)));
    }

    public double getMotionX() {
        return getPlayerKnockback().map(v -> v.x).orElse(0.0);
    }

    public double getMotionY() {
        return getPlayerKnockback().map(v -> v.y).orElse(0.0);
    }

    public double getMotionZ() {
        return getPlayerKnockback().map(v -> v.z).orElse(0.0);
    }
}
