package de.totemonly;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class TotemOnly implements ClientModInitializer {
	public static boolean enabled = true;
	public static boolean message = true;
	public static KeyMapping menuKey;
	public static KeyMapping toggleKey;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("totemonly.properties");

	@Override
	public void onInitializeClient() {
		load();
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("totemonly", "main"));
		menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.totemonly.menu", InputConstants.KEY_O, category));
		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.totemonly.toggle", InputConstants.KEY_K, category));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (menuKey.consumeClick()) mc.gui.setScreen(new SettingsScreen());
			while (toggleKey.consumeClick()) {
				enabled = !enabled;
				save();
				if (mc.player != null) mc.player.sendOverlayMessage(Component.literal("Totem Only: " + (enabled ? "AN" : "AUS")));
			}
		});
	}

	/** true = dieses Item darf nicht in die Offhand. */
	public static boolean blocked(ItemStack stack) {
		return enabled && !stack.isEmpty() && !stack.is(Items.TOTEM_OF_UNDYING);
	}

	public static void warn() {
		Minecraft mc = Minecraft.getInstance();
		if (message && mc.player != null) mc.player.sendOverlayMessage(Component.literal("Nur Totems in die Offhand!"));
	}

	private static void load() {
		if (!Files.exists(FILE)) return;
		Properties p = new Properties();
		try (var in = Files.newInputStream(FILE)) {
			p.load(in);
			enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
			message = Boolean.parseBoolean(p.getProperty("message", "true"));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("enabled", String.valueOf(enabled));
		p.setProperty("message", String.valueOf(message));
		try (var out = Files.newOutputStream(FILE)) {
			p.store(out, "Totem Only");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
