package io.github.egorka2000.tf2mc.client.mixin;

import io.github.egorka2000.tf2mc.weapon.Pistol;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/**
 * Удержанная правая кнопка у игры срабатывает раз в 4 тика, а пистолет стреляет раз в 3. С
 * пистолетом в руке нажатие повторяется каждый тик; темп стрельбы держит сервер.
 */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
	@Shadow
	public LocalPlayer player;

	@Shadow
	private int rightClickDelay;

	// RETURN, а не TAIL: метод выходит раньше конца, когда предмет сработал.
	@Inject(method = "startUseItem", at = @At("RETURN"))
	private void tf2mc$repeatPistol(CallbackInfo ci) {
		if (rightClickDelay > 1 && player != null && player.getMainHandItem().is(Pistol.ITEM)) {
			rightClickDelay = 1;
		}
	}
}
