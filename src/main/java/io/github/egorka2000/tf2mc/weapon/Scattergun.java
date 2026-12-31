package io.github.egorka2000.tf2mc.weapon;

import io.github.egorka2000.tf2mc.physics.ExplosionMath;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

/**
 * Обрез Scout (Scattergun), основное оружие: 10 дробин по 6 урона, как у дробовика, но в упор
 * 175%, а не 150%. Числа — TF2 Wiki, страница Scattergun (docs/05-sources.md).
 */
public final class Scattergun {
	private static final Hitscan.Shot SHOT = new Hitscan.Shot(10, 6.0, 0.0675, ExplosionMath.RANGE_NEAR_SCATTERGUN);

	/** Оружие: предмет, боезапас, стрельба. */
	public static final ClipWeapon WEAPON = new ClipWeapon("scattergun", "scattergun_ammo", Magazine.Rules.SCATTERGUN,
			Tf2Sounds.SCATTERGUN_SHOOT, Tf2Sounds.SCATTERGUN_RELOAD, Scattergun::shoot);

	/** Предмет-обрез. Выдаётся вместе с классом. */
	public static final Item ITEM = WEAPON.item();

	private Scattergun() {
	}

	private static void shoot(ServerPlayer player) {
		Hitscan.shoot(player, SHOT, true);
	}
}
