package de.totemonly.mixin;

import de.totemonly.TotemOnly;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Blockiert Klicks im Inventar, die etwas anderes als ein Totem in die Offhand legen. */
@Mixin(MultiPlayerGameMode.class)
public class GameModeMixin {
	@Inject(method = "handleContainerInput", at = @At("HEAD"), cancellable = true)
	private void totemonly$click(int containerId, int slotNum, int button, ContainerInput input, Player player, CallbackInfo ci) {
		AbstractContainerMenu menu = player.containerMenu;
		if (menu.containerId != containerId || slotNum < 0 || slotNum >= menu.slots.size()) return;

		Slot slot = menu.getSlot(slotNum);
		boolean offhand = slot.container instanceof Inventory && slot.getContainerSlot() == Inventory.SLOT_OFFHAND;
		boolean block = false;

		if (offhand && (input == ContainerInput.PICKUP || input == ContainerInput.QUICK_CRAFT)) {
			block = TotemOnly.blocked(menu.getCarried()); // normales Reinlegen
		} else if (input == ContainerInput.SWAP && button == Inventory.SLOT_OFFHAND) {
			block = TotemOnly.blocked(slot.getItem()); // F über einem Item
		} else if (input == ContainerInput.SWAP && offhand) {
			block = TotemOnly.blocked(player.getInventory().getItem(button)); // Zahlentaste über Offhand
		} else if (input == ContainerInput.QUICK_MOVE && !offhand && menu == player.inventoryMenu) {
			// Shift-Klick schiebt z.B. Schilde automatisch in die Offhand
			block = player.getEquipmentSlotForItem(slot.getItem()) == EquipmentSlot.OFFHAND
					&& TotemOnly.blocked(slot.getItem());
		}

		if (block) {
			TotemOnly.warn();
			ci.cancel();
		}
	}
}
