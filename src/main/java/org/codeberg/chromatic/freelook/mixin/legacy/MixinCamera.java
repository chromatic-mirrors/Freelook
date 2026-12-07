/*!stonecutter-disabled
package org.codeberg.chromatic.freelook.mixin.legacy;

import net.minecraft.client.render.Camera;
import net.minecraft.entity.living.player.PlayerEntity;
import org.codeberg.chromatic.freelook.handler.FreelookHandler;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Camera.class)
public abstract class MixinCamera {

    @Redirect(
            method = "setup",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/living/player/PlayerEntity;pitch:F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private static float modifyPitch(PlayerEntity player) {
        return FreelookHandler.INSTANCE.cameraPitch(player, player.pitch);
    }

    @Redirect(
            method = "setup",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/living/player/PlayerEntity;yaw:F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private static float modifyYaw(PlayerEntity player) {
        return FreelookHandler.INSTANCE.cameraYaw(player, player.yaw);
    }

}
*/