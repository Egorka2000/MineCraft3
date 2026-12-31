package io.github.egorka2000.tf2mc.weapon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MagazineTest {
	private static final Magazine.Rules RULES = Magazine.Rules.ROCKET_LAUNCHER;

	private static Magazine ticks(Magazine magazine, int count) {
		Magazine state = magazine;

		for (int i = 0; i < count; i++) {
			state = state.tick(RULES);
		}

		return state;
	}

	@Test
	void rocketLauncherMatchesVerifiedNumbers() {
		// docs/05-sources.md: обойма 4, запас 20, выстрел раз в 0,8 с, перезарядка 0,92 с и 0,8 с.
		assertEquals(4, RULES.clipSize());
		assertEquals(20, RULES.reserveSize());
		assertEquals(16, RULES.fireInterval());
		assertEquals(18, RULES.firstReloadTicks());
		assertEquals(16, RULES.nextReloadTicks());
	}

	@Test
	void fullMagazineStaysFull() {
		assertEquals(RULES.full(), ticks(RULES.full(), 100));
	}

	@Test
	void fireSpendsRoundAndStartsCooldown() {
		Magazine after = RULES.full().fire(RULES);

		assertEquals(3, after.clip());
		assertEquals(20, after.reserve());
		assertFalse(after.canFire());
		// Пауза длится ровно интервал выстрела.
		assertFalse(ticks(after, RULES.fireInterval() - 1).canFire());
		assertTrue(ticks(after, RULES.fireInterval()).canFire());
	}

	@Test
	void fourShotsEmptyTheClip() {
		Magazine state = RULES.full();

		for (int shot = 0; shot < 4; shot++) {
			state = ticks(state.fire(RULES), RULES.fireInterval());
		}

		// Между выстрелами перезарядка не успевает зарядить ни одной ракеты.
		assertEquals(0, state.clip());
		assertEquals(20, state.reserve());
		assertFalse(state.canFire());
	}

	@Test
	void firingEmptyClipIsRejected() {
		Magazine empty = new Magazine(0, 20, 0, 0, 0);

		assertThrows(IllegalStateException.class, () -> empty.fire(RULES));
	}

	@Test
	void firstRoundReloadsSlowerThanTheRest() {
		Magazine empty = new Magazine(0, 20, 0, 0, 0);

		assertEquals(0, ticks(empty, RULES.firstReloadTicks() - 1).clip());
		assertEquals(1, ticks(empty, RULES.firstReloadTicks()).clip());
		assertEquals(1, ticks(empty, RULES.firstReloadTicks() + RULES.nextReloadTicks() - 1).clip());
		assertEquals(2, ticks(empty, RULES.firstReloadTicks() + RULES.nextReloadTicks()).clip());
	}

	@Test
	void fullReloadTakesRoundsFromReserve() {
		Magazine empty = new Magazine(0, 20, 0, 0, 0);
		Magazine reloaded = ticks(empty, RULES.firstReloadTicks() + 3 * RULES.nextReloadTicks());

		assertEquals(4, reloaded.clip());
		assertEquals(16, reloaded.reserve());
		// Полная обойма больше не заряжается.
		assertEquals(reloaded.clip(), ticks(reloaded, 100).clip());
		assertEquals(16, ticks(reloaded, 100).reserve());
	}

	@Test
	void reloadStopsWhenReserveIsEmpty() {
		Magazine low = new Magazine(0, 2, 0, 0, 0);
		Magazine after = ticks(low, 200);

		assertEquals(2, after.clip());
		assertEquals(0, after.reserve());
	}

	@Test
	void shotInterruptsReloadAndNextOneIsFirstAgain() {
		// Одна ракета в обойме, вторая почти заряжена.
		Magazine reloading = ticks(new Magazine(1, 20, 0, 0, 0), RULES.firstReloadTicks() - 1);
		assertEquals(1, reloading.clip());

		Magazine fired = reloading.fire(RULES);
		assertEquals(0, fired.clip());
		assertEquals(20, fired.reserve());

		// После паузы заряжание начинается заново и длится как для первой ракеты.
		Magazine afterCooldown = ticks(fired, RULES.fireInterval());
		assertEquals(0, ticks(afterCooldown, RULES.firstReloadTicks() - 1).clip());
		assertEquals(1, ticks(afterCooldown, RULES.firstReloadTicks()).clip());
	}

	@Test
	void holsteredWeaponDoesNotReloadAndRestartsFromFirstRound() {
		// Пустая обойма, первая ракета почти заряжена.
		Magazine reloading = ticks(new Magazine(0, 20, 0, 0, 0), RULES.firstReloadTicks() - 1);
		assertEquals(0, reloading.clip());

		// Оружие убрано: сколько ни жди, ракет не прибавляется, прогресс сбрасывается.
		Magazine holstered = reloading;
		for (int i = 0; i < 200; i++) {
			holstered = holstered.holsteredTick();
		}
		assertEquals(new Magazine(0, 20, 0, 0, 0), holstered);

		// В руках снова: первая ракета опять заряжается полный срок.
		assertEquals(0, ticks(holstered, RULES.firstReloadTicks() - 1).clip());
		assertEquals(1, ticks(holstered, RULES.firstReloadTicks()).clip());
	}

	@Test
	void cooldownRunsWhileHolstered() {
		Magazine fired = RULES.full().fire(RULES);
		Magazine holstered = fired;

		for (int i = 0; i < RULES.fireInterval(); i++) {
			holstered = holstered.holsteredTick();
		}

		assertTrue(holstered.canFire(), "пауза после выстрела не прошла, пока оружие убрано");
	}

	@Test
	void reserveIsClampedToRules() {
		Magazine state = new Magazine(4, 10, 0, 0, 0);

		assertEquals(20, state.addReserve(500, RULES).reserve());
		assertEquals(0, state.addReserve(-500, RULES).reserve());
		assertEquals(7, state.withReserve(7, RULES).reserve());
	}

	@Test
	void deployBlocksFireAndReloadForHalfSecond() {
		// Обойма неполная, пауза после выстрела прошла: ракетницу только что взяли в руку.
		Magazine drawn = new Magazine(2, 20, 0, 0, 0).deploy(RULES);

		assertFalse(drawn.canFire(), "сразу после доставания выстрелить нельзя");
		Magazine almost = ticks(drawn, RULES.deployTicks() - 1);
		assertFalse(almost.canFire(), "за тик до конца доставания выстрелить нельзя");
		assertEquals(0, almost.reloadTicks(), "во время доставания перезарядка не идёт");

		Magazine ready = ticks(drawn, RULES.deployTicks());
		assertTrue(ready.canFire(), "после доставания можно стрелять");
		assertTrue(ready.tick(RULES).reloadTicks() > 0, "после доставания начинается перезарядка");
	}

	@Test
	void deployKeepsLongerFirePause() {
		Magazine fired = new Magazine(3, 20, 0, 0, 0).fire(RULES);

		assertEquals(RULES.fireInterval(), fired.deploy(RULES).fireCooldown(), "доставание не сокращает паузу после выстрела");
	}

	@Test
	void negativeStateIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> new Magazine(-1, 0, 0, 0, 0));
	}

	/** Выдуманные числа: проверяется правило, а не оружие. */
	private static final Magazine.Rules WHOLE = new Magazine.Rules(5, 9, 2, 4, 4, 10, true);

	@Test
	void wholeClipReloadFillsAtOnce() {
		Magazine state = new Magazine(1, 9, 0, 0, 0);

		for (int i = 0; i < 4; i++) {
			assertEquals(1, state.clip());
			state = state.tick(WHOLE);
		}

		// Вся обойма разом: из запаса ушло ровно недостающее.
		assertEquals(5, state.clip());
		assertEquals(5, state.reserve());
		assertEquals(WeaponAction.RELOAD_END, WeaponAction.reload(state, state.tick(WHOLE)));
	}

	@Test
	void wholeClipReloadTakesWhatIsLeft() {
		Magazine state = new Magazine(1, 2, 0, 0, 0);

		for (int i = 0; i < 20; i++) {
			state = state.tick(WHOLE);
		}

		assertEquals(3, state.clip());
		assertEquals(0, state.reserve());
	}

	@Test
	void scoutWeaponsMatchVerifiedNumbers() {
		// docs/05-sources.md: обрез 6 / 32, 0,625 с, 0,7 с и 0,5 с; пистолет 12 / 36, 0,15 с, 1,005 с на обойму.
		assertEquals(new Magazine.Rules(6, 32, 13, 14, 10, 10, false), Magazine.Rules.SCATTERGUN);
		assertEquals(new Magazine.Rules(12, 36, 3, 20, 20, 10, true), Magazine.Rules.PISTOL);
	}
}
