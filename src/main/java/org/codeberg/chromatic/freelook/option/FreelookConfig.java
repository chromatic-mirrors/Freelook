package org.codeberg.chromatic.freelook.option;

import org.codeberg.chromatic.freelook.handler.FreelookHandler;

//? if 1.8.9 {
/*import org.polyfrost.oneconfig.internal.legacy.InputConstants;
*///?} else
import com.mojang.blaze3d.platform.InputConstants;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.Property;
import org.polyfrost.oneconfig.api.config.v1.annotations.*;
import org.polyfrost.oneconfig.api.toggle.v1.ModToggle;
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper;
import org.polyfrost.oneconfig.api.ui.v1.keybind.OneConfigKeybind;

public class FreelookConfig extends Config {
    @Switch(
            title = "Enabled",
            category = "General", subcategory = "Activation"
    )
    public static boolean enabled = true;

    @Keybind(
            title = "Activate Freelook",
            category = "General", subcategory = "Activation"
    )
    public static OneConfigKeybind activationKey = KeybindHelper.builder()
            .key(InputConstants.KEY_Z)
            .action(FreelookHandler.INSTANCE::setKeyDown)
            .build();

    @Dropdown(
            title = "Press Mode",
            options = { "Hold", "Quick Press", "Toggle" },
            category = "General", subcategory = "Activation"
    )
    public static int pressMode = 1;

    @Slider(
            title = "Hold Threshold",
            min = 50f, max = 1000f, step = 50f,
            category = "General", subcategory = "Activation"
    )
    public static float holdThreshold = 300f;

    @Dropdown(
            title = "Perspective Type",
            options = { "First Person", "Third Person (Back)", "Third Person (Front)" },
            category = "General", subcategory = "Perspective"
    )
    public static int perspectiveType = 1;

    @Dropdown(
            title = "On Cycle Change",
            options = { "Cycle and Freelook", "Stop Freelook", "Block Camera Cycle", "Exit Freelook" },
            category = "General", subcategory = "Perspective"
    )
    public static int onCycleChange = 1;

    @Slider(
            title = "Sensitivity (%)",
            min = 10f, max = 200f, step = 5f,
            category = "Camera", subcategory = "Movement"
    )
    public static float sensitivity = 100f;

    @Switch(
            title = "Smooth Camera",
            category = "Camera", subcategory = "Movement"
    )
    public static boolean smoothCamera = true;

    @Slider(
            title = "Cinematic Camera (%)",
            min = 0f, max = 100f, step = 5f,
            category = "Camera", subcategory = "Movement"
    )
    public static float cinematicCamera = 0f;

    @Accordion(
            title = "Pitch",
            category = "Camera", subcategory = "Axes"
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
            title = "Yaw",
            category = "Camera", subcategory = "Axes"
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

    public final ModToggle enabledToggle = new ModToggle() {
        @Override
        public boolean isEnabled() {
            return enabled;
        }

        @Override
        public void setEnabled(boolean value) {
            Property.<Boolean>recast(getProperty("enabled")).set(value);
        }
    };
}
