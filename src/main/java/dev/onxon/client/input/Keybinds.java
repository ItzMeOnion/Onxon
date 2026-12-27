package dev.onxon.client.input;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class Keybinds {
    // Translation keys are defined in assets/onxon-client/lang/en_us.json.
    // VERIFY for 1.21.11: KeyBinding category argument may need a KeyBinding.Category instead of a String.
    public static final KeyBinding OPEN_MENU = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.onxon-client.open_menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "key.categories.onxon-client"
    ));

    private Keybinds() {}

    /** Forces class initialisation, which registers the key binding. Call once from the entrypoint. */
    public static void init() {
        // Intentionally empty: loading this class runs the registration above.
    }
}
