/*!stonecutter-disabled
package org.codeberg.chromatic.freelook.mixin.legacy;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import org.codeberg.chromatic.freelook.handler.FreelookHandler;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GameRenderer.class)
public abstract class MixinGameRenderer {

    @WrapOperation(
            method = "transformCamera",
            at = {
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/entity/Entity;yaw:F",
                            opcode = Opcodes.GETFIELD
                    ),
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/entity/Entity;lastYaw:F",
                            opcode = Opcodes.GETFIELD
                    )
            }
    )
    private float modifyYaw(Entity entity, Operation<Float> original) {
        return FreelookHandler.INSTANCE.cameraYaw(entity, original.call(entity));
    }

    @WrapOperation(
            method = "transformCamera",
            at = {
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/entity/Entity;pitch:F",
                            opcode = Opcodes.GETFIELD
                    ),
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/entity/Entity;lastPitch:F",
                            opcode = Opcodes.GETFIELD
                    )
            }
    )
    private float modifyPitch(Entity entity, Operation<Float> original) {
        return FreelookHandler.INSTANCE.cameraPitch(entity, original.call(entity));
    }

    @ModifyArg(
            method = "transformCamera",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;translatef(FFF)V",
                    ordinal = 2
            ),
            index = 2
    )
    private float adjustCameraDistance(float z) {
        return FreelookHandler.INSTANCE.applySmoothScale(z);
    }

    @ModifyExpressionValue(
            method = {"render(FJ)V", "tick"},
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/options/GameOptions;smoothCamera:Z",
                    opcode = Opcodes.GETFIELD
            )
    )
    private boolean useCinematicCamera(boolean original) {
        return original || FreelookHandler.INSTANCE.useCinematicCamera();
    }

    @ModifyArg(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/util/SmoothUtil;smooth(FF)F"
            ),
            index = 1
    )
    private float scaleCinematicSmoothing(float factor) {
        return (float) FreelookHandler.INSTANCE.cinematicSmoothing(factor);
    }

}
*/