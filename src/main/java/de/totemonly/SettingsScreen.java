package de.totemonly;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
	private KeyMapping waiting; // Taste, die gerade neu belegt wird

	public SettingsScreen() {
		super(Component.literal("Totem Only"));
	}

	@Override
	protected void init() {
		int x = width / 2 - 100;
		int y = height / 2 - 70;
		addRenderableWidget(new StringWidget(x, y, 200, 20, title, font));
		add(x, y + 24, "Mod: " + onOff(TotemOnly.enabled), () -> TotemOnly.enabled = !TotemOnly.enabled);
		add(x, y + 48, "Meldung: " + onOff(TotemOnly.message), () -> TotemOnly.message = !TotemOnly.message);
		add(x, y + 72, "Menü-Taste: " + keyName(TotemOnly.menuKey), () -> waiting = TotemOnly.menuKey);
		add(x, y + 96, "An/Aus-Taste: " + keyName(TotemOnly.toggleKey), () -> waiting = TotemOnly.toggleKey);
		add(x, y + 128, "Fertig", this::onClose);
	}

	private void add(int x, int y, String text, Runnable action) {
		addRenderableWidget(Button.builder(Component.literal(text), button -> {
			action.run();
			TotemOnly.save();
			if (minecraft.gui.screen() == this) rebuildWidgets();
		}).bounds(x, y, 200, 20).build());
	}

	private static String onOff(boolean value) {
		return value ? "AN" : "AUS";
	}

	private String keyName(KeyMapping key) {
		return waiting == key ? "> drücke Taste <" : key.getTranslatedKeyMessage().getString();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (waiting == null) return super.keyPressed(event);
		// ESC = Taste entfernen
		waiting.setKey(event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
		waiting = null;
		KeyMapping.resetMapping();
		minecraft.options.save();
		rebuildWidgets();
		return true;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
