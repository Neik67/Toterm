package de.totemonly.mixin;

import de.totemonly.TotemOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Blockiert die F-Taste, wenn kein Totem in der Haupthand ist. */
@Mixin(ClientCommonPacketListenerImpl.class)
public class ConnectionMixin {
	@Inject(method = "send", at = @At("HEAD"), cancellable = true)
	private void totemonly$send(Packet<?> packet, CallbackInfo ci) {
		var player = Minecraft.getInstance().player;
		if (player != null
				&& packet instanceof ServerboundPlayerActionPacket action
				&& action.getAction() == ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND
				&& TotemOnly.blocked(player.getMainHandItem())) {
			TotemOnly.warn();
			ci.cancel();
		}
	}
}
