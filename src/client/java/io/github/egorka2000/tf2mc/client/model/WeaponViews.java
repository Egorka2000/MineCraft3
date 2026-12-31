package io.github.egorka2000.tf2mc.client.model;

import java.util.List;
import java.util.Optional;

import io.github.egorka2000.tf2mc.clazz.TfClass;
import io.github.egorka2000.tf2mc.weapon.Bat;
import io.github.egorka2000.tf2mc.weapon.Pistol;
import io.github.egorka2000.tf2mc.weapon.RocketLauncher;
import io.github.egorka2000.tf2mc.weapon.Scattergun;
import io.github.egorka2000.tf2mc.weapon.Shotgun;
import io.github.egorka2000.tf2mc.weapon.Shovel;
import io.github.egorka2000.tf2mc.weapon.Tf2Weapons;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Оружие мода, которое рисуется моделью TF2, и его анимации ({@link WeaponView}). */
public final class WeaponViews {
	public static final WeaponView ROCKET_LAUNCHER = new WeaponView(RocketLauncher.ITEM, WeaponView.PRIMARY,
			"models/weapons/c_models/c_rocketlauncher/c_rocketlauncher",
			"dh_draw", "dh_idle", "dh_fire", "dh_reload_start", "dh_reload_loop", "dh_reload_finish");

	public static final WeaponView SHOTGUN = new WeaponView(Shotgun.ITEM, WeaponView.SECONDARY,
			"models/weapons/c_models/c_shotgun/c_shotgun",
			"draw", "idle", "fire", "reload_start", "reload_loop", "reload_end");

	/** У рук TF2 три замаха лопатой (a, b и критический c); мод играет первый. */
	public static final WeaponView SHOVEL = new WeaponView(Shovel.ITEM, WeaponView.MELEE,
			"models/weapons/c_models/c_shovel/c_shovel",
			"s_draw", "s_idle", "s_swing_a", null, null, null);

	public static final WeaponView SCATTERGUN = new WeaponView(Scattergun.ITEM, WeaponView.PRIMARY,
			"models/weapons/c_models/c_scattergun/c_scattergun",
			"sg_draw", "sg_idle", "sg_fire", "sg_reload_start", "sg_reload_loop", "sg_reload_end");

	/** Обойма меняется целиком одной анимацией: повтора и конца у перезарядки нет, после неё — ожидание. */
	public static final WeaponView PISTOL = new WeaponView(Pistol.ITEM, WeaponView.SECONDARY,
			"models/weapons/c_models/c_pistol/c_pistol",
			"p_draw", "p_idle", "p_fire", "p_reload", "p_idle", null);

	/** Как у лопаты, из трёх замахов мод играет первый. */
	public static final WeaponView BAT = new WeaponView(Bat.ITEM, WeaponView.MELEE,
			"models/weapons/c_models/c_bat/c_bat",
			"b_draw", "b_idle", "b_swing_a", null, null, null);

	/** Всё оружие, которое рисуется моделью TF2. */
	public static final List<WeaponView> ALL = List.of(ROCKET_LAUNCHER, SHOTGUN, SHOVEL, SCATTERGUN, PISTOL, BAT);

	private WeaponViews() {
	}

	/** Модели оружия класса: только их и нужно загружать вместе с его телом и руками. */
	public static List<String> models(TfClass tfClass) {
		List<Item> items = Tf2Weapons.loadout(tfClass).items();
		return ALL.stream().filter(view -> items.contains(view.item())).map(WeaponView::model).toList();
	}

	/** Оружие TF2 в этой руке; пусто, если там не оружие мода. */
	public static Optional<WeaponView> of(ItemStack stack) {
		return ALL.stream().filter(view -> stack.is(view.item())).findFirst();
	}
}
