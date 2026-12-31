package io.github.egorka2000.tf2mc.weapon;

import java.util.Map;
import java.util.WeakHashMap;

import io.github.egorka2000.tf2mc.physics.ExplosionMath;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

/**
 * Пистолет Scout, второе оружие: пуля 15 урона, в упор 150%, вдали 52,8%. Перезарядка меняет
 * обойму целиком. Числа и источники — docs/05-sources.md.
 */
public final class Pistol {
	/** Сколько тиков после выстрела разброс возвращается к нулю: 1,25 с. Пуля после такой паузы летит точно в прицел. */
	public static final int ACCURACY_TICKS = 25;

	private static final Hitscan.Shot SHOT = new Hitscan.Shot(1, 15.0, 0.04, ExplosionMath.RANGE_NEAR_BULLET);

	/** Возраст игрока в тиках в момент последнего выстрела. Только поток сервера; ушедшие игроки забываются сами. */
	private static final Map<ServerPlayer, Integer> LAST_SHOT = new WeakHashMap<>();

	/** Оружие: предмет, боезапас, стрельба. */
	public static final ClipWeapon WEAPON = new ClipWeapon("pistol", "pistol_ammo", Magazine.Rules.PISTOL,
			Tf2Sounds.PISTOL_SHOOT, Tf2Sounds.PISTOL_RELOAD, Pistol::shoot);

	/** Предмет-пистолет. Выдаётся вместе с классом. */
	public static final Item ITEM = WEAPON.item();

	private Pistol() {
	}

	private static void shoot(ServerPlayer player) {
		Integer last = LAST_SHOT.put(player, player.tickCount);
		Hitscan.shoot(player, SHOT, last == null || player.tickCount - last >= ACCURACY_TICKS);
	}
}
