package io.github.egorka2000.tf2mc.client.model;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.egorka2000.tf2mc.Tf2Mc;
import io.github.egorka2000.tf2mc.clazz.PlayerClasses;
import io.github.egorka2000.tf2mc.sourcemodel.AnimationSet;
import io.github.egorka2000.tf2mc.sourcemodel.Pose;
import io.github.egorka2000.tf2mc.team.Teams;
import io.github.egorka2000.tf2mc.team.TfTeam;
import io.github.egorka2000.tf2mc.weapon.Tf2Sounds;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/**
 * Руки класса с оружием мода от первого лица из расширительного пака вместо руки Стива.
 *
 * <p>Модель рук TF2 стоит началом координат в глазах игрока и смотрит по оси x Source — так же,
 * как модель персонажа после анимации, поэтому годится тот же перевод в оси Minecraft. TF2 рисует
 * руки с углом обзора {@code viewmodel_fov} 54° по горизонтали экрана 4:3, игра — с вертикальным
 * углом 70°; поперёк взгляда модель растягивается, чтобы на экране она была того же размера.
 */
public final class ViewModelRenderer {
	/** Угол обзора рук TF2 по умолчанию, градусы. Источник — docs/05-sources.md. */
	static final double VIEWMODEL_FOV = 54.0;

	private static final ViewModelSounds SOUNDS = new ViewModelSounds();

	private ViewModelRenderer() {
	}

	/**
	 * Звук из анимации рук (помпа дробовика, доставание оружия) — по имени TF2, только самому
	 * игроку. Звучит, только если пак принёс звук с этим именем.
	 */
	private static void play(Minecraft minecraft, LocalPlayer player, String name) {
		Identifier id = Tf2Mc.id(name.toLowerCase(Locale.ROOT));

		// Звуки заряжания играет сервер, когда патрон попал в обойму: из анимации рук они прозвучали бы дважды.
		if (Set.of(Tf2Sounds.ROCKET_LAUNCHER_RELOAD.location(), Tf2Sounds.SHOTGUN_RELOAD.location()).contains(id) || minecraft.getSoundManager().getSoundEvent(id) == null) {
			return;
		}

		minecraft.getSoundManager().play(new EntityBoundSoundInstance(SoundEvent.createVariableRangeEvent(id), SoundSource.PLAYERS, 1.0F, 1.0F,
				player, player.getRandom().nextLong()));
	}

	/**
	 * Рисует руки TF2, если игрок с классом держит оружие мода и в паке есть руки с анимациями и модель этого оружия.
	 *
	 * @return нарисованы ли руки: тогда руку Стива и предмет игра не рисует
	 */
	public static boolean submit(float partialTicks, PoseStack poseStack, SubmitNodeCollector collector, PlayerRenderState playerState,
			FirstPersonHandsAndItemsRenderState hands) {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		Optional<SourceModels.PlayerMesh> model = player == null ? Optional.empty() : PlayerClasses.get(player).flatMap(ClassModels::viewModel);

		if (player == null || model.isEmpty() || playerState.avatarRenderState == null || hands.isScoping) {
			return false;
		}

		WeaponView view = WeaponViews.of(hands.mainHandItem).filter(held -> model.get().weapon(held.model()).isPresent()).orElse(null);
		float now = (player.tickCount + partialTicks) / 20.0F;
		AnimationSet set = model.get().animations().orElseThrow();
		ViewModels.Frame frame = ViewModels.frame(view, now, name -> duration(set, name));
		Optional<AnimationSet.Sequence> sequence = frame == null ? Optional.empty() : set.sequence(frame.sequence());

		for (AnimationSet.Event event : SOUNDS.advance(sequence.orElse(null), frame == null ? 0.0F : frame.cycle())) {
			play(minecraft, player, event.options());
		}

		if (sequence.isEmpty()) {
			return false;
		}

		SourceModels.SkinnedMesh arms = model.get().body();
		SourceModels.SkinnedMesh weapon = model.get().weapon(view.model()).orElseThrow();
		Pose pose = set.sampleWithLayers(sequence.get(), frame.cycle(), new float[set.parameters().size()]);
		float[] world = pose.worldMatrices(arms.bones());
		int family = Teams.get(player).orElse(TfTeam.RED) == TfTeam.BLU ? SourceModels.BLU : SourceModels.RED;
		int light = playerState.avatarRenderState.lightCoords;
		float stretch = stretch();

		poseStack.pushPose();
		// Покачивание при повороте взгляда — как у руки Стива.
		poseStack.rotateDegrees(Axis.XP, (hands.viewXRot - hands.xBob) * 0.1F);
		poseStack.rotateDegrees(Axis.YP, (hands.viewYRot - hands.yBob) * 0.1F);
		poseStack.scale(stretch, stretch, 1.0F);
		SourcePlayerRenderer.submit(collector, poseStack, arms, arms.skin(pose.skinMatrices(arms.bones())), family, light, OverlayTexture.NO_OVERLAY);
		SourcePlayerRenderer.submit(collector, poseStack, weapon, weapon.skin(Pose.attachedSkinMatrices(weapon.bones(), arms.bones(), world)), family, light,
				OverlayTexture.NO_OVERLAY);
		poseStack.popPose();
		return true;
	}

	/**
	 * Во сколько раз растянуть модель поперёк взгляда. Угол TF2 задан по горизонтали экрана 4:3;
	 * по вертикали он меньше: {@code 2·atan(tan(54°/2)·3/4)} ≈ 41,9°.
	 */
	static float stretch() {
		double tf2Vertical = Math.atan(Math.tan(Math.toRadians(VIEWMODEL_FOV / 2.0)) * 3.0 / 4.0);
		return (float) (Math.tan(Math.toRadians(Camera.BASE_HUD_FOV / 2.0)) / Math.tan(tf2Vertical));
	}

	private static double duration(AnimationSet set, String name) {
		return set.sequence(name).map(sequence -> {
			AnimationSet.Animation animation = set.animations().get(sequence.animation(0, 0));
			return Math.max(1, animation.frames() - 1) / (double) Math.max(1.0F, animation.fps());
		}).orElse(1.0);
	}
}
