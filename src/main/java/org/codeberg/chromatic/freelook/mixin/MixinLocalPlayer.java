package org.codeberg.chromatic.freelook.mixin;

//~ if >1.8.9 'entity.living.player.LocalClientPlayerEntity' -> 'player.LocalPlayer'
import net.minecraft.client.player.LocalPlayer;
import org.codeberg.chromatic.freelook.util.CameraStateTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

//~ if >1.8.9 'LocalClientPlayerEntity' -> 'LocalPlayer'
@Mixin(LocalPlayer.class)
public class MixinLocalPlayer implements CameraStateTracker {

    @Unique
    private float freelook$pitch, freelook$yaw;

    @Override
    public float freelook$getPitch() {
        return freelook$pitch;
    }

    @Override
    public float freelook$getYaw() {
        return freelook$yaw;
    }

    @Override
    public void freelook$setPitch(float pitch) {
        this.freelook$pitch = pitch;
    }

    @Override
    public void freelook$setYaw(float yaw) {
        this.freelook$yaw = yaw;
    }

}
