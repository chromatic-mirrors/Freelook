package org.codeberg.chromatic.freelook.mixin;

import org.codeberg.chromatic.freelook.handler.FreelookHandler;
import org.codeberg.chromatic.freelook.option.FreelookConfig;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
//? if >1.8.9
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
//~ if >1.8.9 'options.GameOptions' -> 'Options'
import net.minecraft.client.Options;
//? if 1.8.9
//import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Minecraft.class)
public class MixinMinecraft {

    //? if >1.8.9 {
    @WrapWithCondition(
            method = "handleKeybinds",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Options;setCameraType(Lnet/minecraft/client/CameraType;)V"
            )
    )
    private boolean overrideCameraCycle(Options instance, CameraType cameraType) {
    //?} else {
    /*@WrapWithCondition(
            method = "tick",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/options/GameOptions;perspective:I",
                    opcode = Opcodes.PUTFIELD,
                    ordinal = 0
            )
    )
    private boolean overrideCameraCycle(GameOptions instance, int perspective) {
    *///?}
        if (!FreelookHandler.INSTANCE.freelookToggled) return true;
        if (FreelookConfig.onCycleChange % 2 == 1) FreelookHandler.INSTANCE.stop();
        return FreelookConfig.onCycleChange < 2;
    }

}
