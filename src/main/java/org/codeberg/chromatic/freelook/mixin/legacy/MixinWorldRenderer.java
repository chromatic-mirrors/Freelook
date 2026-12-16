/*!stonecutter-disabled
package org.codeberg.chromatic.freelook.mixin.legacy;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.Entity;
import org.codeberg.chromatic.freelook.handler.FreelookHandler;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer {

    @WrapOperation(
            method = {"setupRender", "getLookVector"},
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;yaw:F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private float modifyYaw(Entity entity, Operation<Float> original) {
        return FreelookHandler.INSTANCE.cameraYaw(entity, original.call(entity));
    }

    @WrapOperation(
            method = "getLookVector",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;lastYaw:F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private float modifyLastYaw(Entity entity, Operation<Float> original) {
        return FreelookHandler.INSTANCE.cameraYaw(entity, original.call(entity));
    }

    @WrapOperation(
            method = {"setupRender", "getLookVector"},
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;pitch:F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private float modifyPitch(Entity entity, Operation<Float> original) {
        return FreelookHandler.INSTANCE.cameraPitch(entity, original.call(entity));
    }

    @WrapOperation(
            method = "getLookVector",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/entity/Entity;lastPitch:F",
                    opcode = Opcodes.GETFIELD
            )
    )
    private float modifyLastPitch(Entity entity, Operation<Float> original) {
        return FreelookHandler.INSTANCE.cameraPitch(entity, original.call(entity));
    }

}
*/