package io.github.egorka2000.tf2mc.weapon;

import net.minecraft.world.item.Item;

/**
 * Бита Scout, оружие ближнего боя: 35 урона, удар раз в 0,5 с через 0,2 с после замаха. Длина и
 * объём удара — как у лопаты: в TF2 они общие для ближнего боя. Числа и источники — docs/05-sources.md.
 */
public final class Bat {
	/** Урон удара. */
	public static final double DAMAGE = 35.0;

	/** Оружие: предмет и удар. */
	public static final MeleeWeapon WEAPON = new MeleeWeapon("bat", Swing.Rules.BAT, new MeleeWeapon.Reach(DAMAGE, Shovel.RANGE, Shovel.HULL),
			Tf2Weapons.MELEE, Tf2Sounds.BAT_MISS, Tf2Sounds.BAT_HIT_WORLD, Tf2Sounds.BAT_HIT_FLESH);

	/** Предмет-бита. Выдаётся вместе с классом. */
	public static final Item ITEM = WEAPON.item();

	private Bat() {
	}
}
