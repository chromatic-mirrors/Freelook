/*!stonecutter-disabled
package org.codeberg.chromatic.freelook.mixin.legacy;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.living.player.PlayerEntity;
import org.codeberg.chromatic.freelook.handler.FreelookHandler;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Camera.class)
public abstract class MixinCamera {

    @WrapOperation(
            method = "setup",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/living/player/PlayerEntity;pitch:F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private static float modifyPitch(PlayerEntity entity, Operation<Float> original) {
        return FreelookHandler.INSTANCE.cameraPitch(entity, original.call(entity));
    }

    @WrapOperation(
            method = "setup",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/living/player/PlayerEntity;yaw:F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private static float modifyYaw(PlayerEntity entity, Operation<Float> original) {
        return FreelookHandler.INSTANCE.cameraYaw(entity, original.call(entity));
    }

}
*/