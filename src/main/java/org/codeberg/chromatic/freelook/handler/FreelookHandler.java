package org.codeberg.chromatic.freelook.handler;

import org.codeberg.chromatic.freelook.option.FreelookConfig;
import org.codeberg.chromatic.freelook.util.CameraController;
import org.codeberg.chromatic.freelook.util.CameraStateTracker;
import net.minecraft.client.Minecraft;
//? if 1.8.9
//import net.minecraft.world.entity.Entity;
import org.polyfrost.oneconfig.api.hypixel.v1.HypixelUtils;
import org.polyfrost.oneconfig.api.ui.v1.ModToggles;

import java.util.Locale;
import java.util.Objects;

public class FreelookHandler {

    public static final FreelookHandler INSTANCE = new FreelookHandler();

    public boolean freelookToggled = false;

    public boolean enabledServer = true;

    private String shownBlockedReason = null;

    int lastPerspective = 0;
    private long pressStartTime = 0;
    private boolean keyDown = false;
    private long smoothStartTime = 0;

    public void tick(Minecraft minecraft) {
        updateModToggle();

        if (!isActive()) {
            stop();
            return;
        }

        handlePerspectiveChange();
        applyMode(keyDown, false);
    }

    private boolean isActive() {
        return FreelookConfig.enabled && blockedReason() == null;
    }

    private String blockedReason() {
        if (isHypixel()) return "Freelook is not allowed on Hypixel.";
        if (!enabledServer) return "This server has disabled Freelook.";
        return null;
    }

    private static boolean isHypixel() {
        if (HypixelUtils.isHypixel()) return true;
        //~ if >1.8.9 'player' -> 'getConnection()'
        var source = Minecraft.getInstance().getConnection();
        if (source == null) return false;
        //~ if >1.8.9 'getServerBrand' -> 'serverBrand'
        String brand = source.serverBrand();
        if (brand == null) return false;
        brand = brand.toLowerCase(Locale.ROOT);
        return brand.contains("hygot") || brand.contains("hypixel");
    }

    private void updateModToggle() {
        String reason = blockedReason();
        if (Objects.equals(reason, shownBlockedReason)) return;
        shownBlockedReason = reason;

        if (reason == null) {
            ModToggles.register("freelook", FreelookConfig.INSTANCE.enabledToggle);
        } else {
            ModToggles.registerReadOnly("freelook", () -> false, () -> reason);
        }
    }

    private void handlePerspectiveChange() {
        int perspective = CameraController.get();
        if (!freelookToggled || perspective == CameraController.activePerspective) return;

        switch (FreelookConfig.onCycleChange) {
            case 0 -> CameraController.activePerspective = perspective;
            case 1 -> {
                stop();
                CameraController.restore(perspective);
            }
            case 2 -> CameraController.restore(CameraController.activePerspective);
            case 3 -> stop();
        }
    }

    public void setKeyDown(boolean down) {
        boolean pressed = down && !keyDown;
        keyDown = down;

        if (!isActive()) return;

        handlePerspectiveChange();
        applyMode(down, pressed);
    }

    private void applyMode(boolean down, boolean pressed) {
        switch (FreelookConfig.pressMode) {
            case 0 -> {
                if (down) start();
                else stop();
            }
            case 1 -> handlePressAndHold(down);
            case 2 -> {
                if (pressed) toggle();
            }
        }
    }

    public void handlePressAndHold(boolean pressed) {
        if (pressed && pressStartTime == 0L) {
            pressStartTime = System.currentTimeMillis();
            toggle();
        } else if (!pressed && pressStartTime != 0L) {
            long pressDuration = System.currentTimeMillis() - pressStartTime;
            pressStartTime = 0L;

            if (pressDuration > FreelookConfig.holdThreshold) {
                stop();
            }
        }
    }

    public void toggle() {
        if (freelookToggled) {
            stop();
        } else {
            start();
        }
    }

    public void start() {
        var player = Minecraft.getInstance().player;
        if (player == null) return;

        if (freelookToggled) return;

        lastPerspective = CameraController.get();

        CameraController.restore(FreelookConfig.perspectiveType);

        smoothStartTime = System.currentTimeMillis();

        if (player instanceof CameraStateTracker tracker) {
            //? if >1.8.9 {
            tracker.freelook$setPitch(player.getXRot());
            tracker.freelook$setYaw(player.getYRot());
            //?} else {
            /*tracker.freelook$setPitch(player.pitch);
            tracker.freelook$setYaw(player.yaw);
            *///?}
        }

        freelookToggled = true;
    }

    public void stop() {
        if (!freelookToggled) return;

        freelookToggled = false;
        CameraController.restore(lastPerspective);
    }

    public float applySmoothScale(float z) {
        long elapsed = System.currentTimeMillis() - smoothStartTime;
        if (!freelookToggled || !FreelookConfig.smoothCamera || elapsed >= 650) return z;

        float progress = (float) (1.0 - Math.pow(2.0, -10.0 * elapsed / 650));
        return z * (0.125f + progress * 0.875f);
    }

    public boolean useCinematicCamera() {
        return freelookToggled && FreelookConfig.cinematicCamera > 0f;
    }

    public double cinematicSmoothing(double vanilla) {
        if (!useCinematicCamera()) return vanilla;

        double scaled = vanilla * 100.0 / FreelookConfig.cinematicCamera;
        return Math.clamp(scaled, vanilla, 1.0);
    }

    //? if 1.8.9 {
    /*public float cameraYaw(Entity entity, float vanilla) {
        return freelookToggled && entity instanceof CameraStateTracker tracker ? tracker.freelook$getYaw() : vanilla;
    }

    public float cameraPitch(Entity entity, float vanilla) {
        return freelookToggled && entity instanceof CameraStateTracker tracker ? tracker.freelook$getPitch() : vanilla;
    }
    *///?}

    public static float calculateCameraRotation(float currentValue, double delta, boolean invert, boolean lock) {
        delta = (delta * 0.15F * (FreelookConfig.sensitivity / 100.0F) * (invert ? -1 : 1));
        float rotation = currentValue + (float) delta;
        return lock ? Math.clamp(rotation, -90.0F, 90.0F) : rotation;
    }

}
