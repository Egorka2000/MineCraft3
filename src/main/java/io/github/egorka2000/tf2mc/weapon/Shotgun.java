package io.github.egorka2000.tf2mc.weapon;

import io.github.egorka2000.tf2mc.physics.ExplosionMath;
import io.github.egorka2000.tf2mc.physics.PelletSpread;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

/**
 * Дробовик Soldier, второе оружие: 10 дробин по 6 урона, попадание мгновенное, по лучу от глаз.
 * Обойма, перезарядка и доставание — общие для оружия с обоймой ({@link ClipWeapon}).
 *
 * <p>Числа — TF2 Wiki, страница Shotgun (docs/05-sources.md): урон дробины 6, в упор 150%, вдали
 * 52,8%; разброс 0,0675; первая дробина летит точно в прицел ({@link PelletSpread}).
 */
public final class Shotgun {
	/** Дробин в одном выстреле. */
	public static final int PELLETS = 10;

	/** Урон одной дробины на среднем расстоянии. */
	public static final double PELLET_DAMAGE = 6.0;

	/** Разброс дроби. */
	public static final double SPREAD = 0.0675;

	private static final Hitscan.Shot SHOT = new Hitscan.Shot(PELLETS, PELLET_DAMAGE, SPREAD, ExplosionMath.RANGE_NEAR_BULLET);

	/** Оружие: предмет, боезапас, стрельба. */
	public static final ClipWeapon WEAPON = new ClipWeapon("shotgun", "shotgun_ammo", Magazine.Rules.SHOTGUN,
			Tf2Sounds.SHOTGUN_SHOOT, Tf2Sounds.SHOTGUN_RELOAD, Shotgun::shoot);

	/** Предмет-дробовик. Выдаётся вместе с классом. */
	public static final Item ITEM = WEAPON.item();

	private Shotgun() {
	}

	/** Выстрел дробью. */
	static void shoot(ServerPlayer player) {
		Hitscan.shoot(player, SHOT, true);
	}
}
