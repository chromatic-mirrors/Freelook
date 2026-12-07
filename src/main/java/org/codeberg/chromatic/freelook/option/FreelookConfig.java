package org.codeberg.chromatic.freelook.option;

import org.codeberg.chromatic.freelook.handler.FreelookHandler;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Property;
import org.polyfrost.oneconfig.api.config.v1.annotations.*;
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper;
import org.polyfrost.oneconfig.api.ui.v1.keybind.OneConfigKeybind;

public class FreelookConfig extends Config {
    @Switch(
            title = "Enabled"
    )
    public static boolean enabled = true;

    @Keybind(
            title = "Activate Freelook"
    )
    public static OneConfigKeybind activationKey = KeybindHelper.builder()
            .action(FreelookHandler.INSTANCE::setKeyDown)
            .build();

    @Dropdown(
            title = "Perspective Type",
            options = { "First Person", "Third Person (Back)", "Third Person (Front)" }
    )
    public static int perspectiveType = 1;

    @Dropdown(
            title = "Press Mode",
            options = { "Hold", "Quick Press", "Toggle" }
    )
    public static int pressMode = 0;

    @Slider(
            title = "Hold Threshold",
            min = 50f, max = 1000f, step = 50f
    )
    public static float holdThreshold = 300f;

    @Dropdown(
            title = "On Cycle Change",
            options = { "Cycle and Freelook", "Stop Freelook", "Block Camera Cycle", "Exit Freelook" }
    )
    public static int onCycleChange = 1;

    @Switch(
            title = "Smooth Camera"
    )
    public static boolean smoothCamera = true;

    @Slider(
            title = "Sensitivity (%)",
            min = 10f, max = 200f, step = 5f
    )
    public static float sensitivity = 100f;

    @Slider(
            title = "Cinematic Camera (%)",
            min = 0f, max = 100f, step = 5f
    )
    public static float cinematicCamera = 0f;

    @Accordion(
            title = "Pitch"
    )
    public static class Pitch {
        @Include
        public static boolean enabled = true;

        @Switch(
                title = "Invert"
        )
        public static boolean invert = false;

        @Switch(
                title = "Lock"
        )
        public static boolean lock = true;
    }

    @Accordion(
            title = "Yaw"
    )
    public static class Yaw {
        @Include
        public static boolean enabled = true;

        @Switch(
                title = "Invert"
        )
        public static boolean invert = false;
    }

    public static final FreelookConfig INSTANCE = new FreelookConfig();

    private FreelookConfig() {
        super("freelook.json", "Freelook", Category.QOL);

        addDependency("Pitch.invert", "Pitch.enabled");
        addDependency("Pitch.lock", "Pitch.enabled");

        addDependency("Yaw.invert", "Yaw.enabled");

        addDependency("holdThreshold", "pressMode", () -> pressMode != 1 ? Property.Display.DISABLED : Property.Display.SHOWN);
    }
}
