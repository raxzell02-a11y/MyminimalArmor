package id.javrock.armoroutline;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class MinimalArmorOutlineClient implements ClientModInitializer {

    public static boolean outlineEnabled = true;
    private static KeyBinding toggleOutlineKey;

    @Override
    public void onInitializeClient() {
        toggleOutlineKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.minimalarmoroutline.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.minimalarmoroutline"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleOutlineKey.wasPressed()) {
                outlineEnabled = !outlineEnabled;
                if (client.player != null) {
                    Text status = outlineEnabled
                            ? Text.literal("ON").formatted(Formatting.AQUA, Formatting.BOLD)
                            : Text.literal("OFF").formatted(Formatting.RED, Formatting.BOLD);
                    client.player.sendMessage(
                            Text.literal("[Armor Outline] ").formatted(Formatting.GRAY)
                                    .append(Text.literal("Status: ").formatted(Formatting.WHITE))
                                    .append(status),
                            true
                    );
                }
            }
        });
    }
}
