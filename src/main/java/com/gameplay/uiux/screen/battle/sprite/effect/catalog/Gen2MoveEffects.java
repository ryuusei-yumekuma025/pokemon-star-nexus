package com.gameplay.uiux.screen.battle.sprite.effect.catalog;

import com.gameplay.uiux.screen.battle.sprite.effect.MoveEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.MoveIds;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.AuraEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.BeamEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.BeamEffect.Wiggle;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.BurstEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ProjectileEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ProjectileEffect.Shape;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ShieldEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ShieldEffect.Style;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.StreamEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.StrikeEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.StrikeEffect.Blow;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.WaveEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.move.FlameWheelEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.move.SacredFireEffect;

import java.util.function.BiConsumer;

//	Hiệu ứng cho chiêu 101-200 (số chiêu theo game chính). Mỗi dòng: id, mã chiêu, kiểu hiệu ứng + bảng màu + tham số; không hai chiêu nào dùng đúng cùng một bộ tham số.
//	Light Screen (113) không nằm ở đây mà do DefaultMoveEffectResolver đăng ký class riêng (LightScreenEffect)
public final class Gen2MoveEffects {

	private Gen2MoveEffects() {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rút gọn tạo hiệu ứng																							*/

	private static MoveEffect strike(EffectPalette c, Blow kind, double size, int hits) {
		return new StrikeEffect(c, kind, size, hits);
	}

	private static MoveEffect shot(EffectPalette c, Shape kind, double size, int count) {
		return new ProjectileEffect(c, kind, size, count);
	}

	private static MoveEffect beam(EffectPalette c, double width, Wiggle wiggle) {
		return new BeamEffect(c, width, wiggle);
	}

	private static MoveEffect stream(EffectPalette c, int count, double spread, double size, double rise, boolean soft) {
		return new StreamEffect(c, count, spread, size, rise, soft);
	}

	private static MoveEffect wave(EffectPalette c, int rings, double size) {
		return new WaveEffect(c, rings, size);
	}

	private static MoveEffect aura(EffectPalette c, int rise, double size) {
		return new AuraEffect(c, rise, size);
	}

	private static MoveEffect shield(EffectPalette c, Style style, double size) {
		return new ShieldEffect(c, style, size);
	}

	private static MoveEffect burst(EffectPalette c, int rays, double size) {
		return new BurstEffect(c, rays, size);
	}

	private static void add(BiConsumer<String, MoveEffect> sink, int id, String code, MoveEffect effect) {
		sink.accept(MoveIds.pokemonMove(id), effect);									//	Khai cả id lẫn mã chiêu: getMoveId() trả dạng nào cũng khớp
		sink.accept(code, effect);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Bảng chiêu																										*/

	public static void registerAll(BiConsumer<String, MoveEffect> sink) {
		EffectPalette N = EffectPalette.NORMAL;

		add(sink, 101, "NIGHT_SHADE", beam(EffectPalette.GHOST, 1.0, Wiggle.SINE));
		add(sink, 102, "MIMIC", wave(EffectPalette.PSYCHIC, 2, 0.9));
		add(sink, 103, "SCREECH", wave(EffectPalette.SILVER, 5, 1.3));
		add(sink, 104, "DOUBLE_TEAM", shield(EffectPalette.SILVER, Style.RINGS, 1.1));
		add(sink, 105, "RECOVER", aura(EffectPalette.GRASS, 1, 1.0));
		add(sink, 106, "HARDEN", shield(EffectPalette.SILVER, Style.PLATES, 1.0));
		add(sink, 107, "MINIMIZE", aura(N, -1, 0.7));
		add(sink, 108, "SMOKESCREEN", stream(EffectPalette.SMOKE, 44, 34, 1.8, 2, true));
		add(sink, 109, "CONFUSE_RAY", shot(EffectPalette.GHOST, Shape.ORB, 0.9, 3));
		add(sink, 110, "WITHDRAW", shield(EffectPalette.WATER, Style.DOME, 0.9));
		add(sink, 111, "DEFENSE_CURL", shield(EffectPalette.GROUND, Style.PLATES, 0.9));
		add(sink, 112, "BARRIER", shield(EffectPalette.PSYCHIC, Style.DOME, 1.1));
		add(sink, 114, "HAZE", stream(N, 30, 34, 1.7, 3, true));
		add(sink, 115, "REFLECT", shield(EffectPalette.PSYCHIC, Style.RINGS, 1.2));
		add(sink, 116, "FOCUS_ENERGY", aura(EffectPalette.GOLD, 1, 0.9));
		add(sink, 117, "BIDE", shield(EffectPalette.FIGHTING, Style.RINGS, 0.9));
		add(sink, 118, "METRONOME", wave(EffectPalette.GOLD, 2, 1.2));
		add(sink, 119, "MIRROR_MOVE", wave(EffectPalette.SILVER, 3, 1.3));
		add(sink, 120, "SELF_DESTRUCT", burst(EffectPalette.GOLD, 12, 1.1));
		add(sink, 121, "EGG_BOMB", shot(N, Shape.ORB, 1.3, 1));
		add(sink, 122, "LICK", strike(EffectPalette.GHOST, Blow.BITE, 0.8, 1));
		add(sink, 123, "SMOG", stream(EffectPalette.SMOKE, 24, 20, 1.2, 6, true));
		add(sink, 124, "SLUDGE", shot(EffectPalette.SLUDGE, Shape.ORB, 1.2, 3));
		add(sink, 125, "BONE_CLUB", strike(EffectPalette.GROUND, Blow.CRUSH, 1.1, 1));
		add(sink, 126, "FIRE_BLAST", shot(EffectPalette.FIRE, Shape.ORB, 1.9, 1));
		add(sink, 128, "CLAMP", strike(EffectPalette.WATER, Blow.BITE, 1.2, 1));
		add(sink, 129, "SWIFT", shot(EffectPalette.GOLD, Shape.NEEDLE, 1.0, 6));
		add(sink, 130, "SKULL_BASH", strike(N, Blow.CRUSH, 1.5, 1));
		add(sink, 131, "SPIKE_CANNON", shot(N, Shape.NEEDLE, 1.1, 5));
		add(sink, 132, "CONSTRICT", strike(EffectPalette.BUG, Blow.CRUSH, 1.0, 2));
		add(sink, 133, "AMNESIA", aura(EffectPalette.PSYCHIC, -1, 0.9));
		add(sink, 134, "KINESIS", shot(EffectPalette.PSYCHIC, Shape.NEEDLE, 1.0, 1));
		add(sink, 135, "SOFT_BOILED", aura(EffectPalette.PINK, 1, 1.2));
		add(sink, 136, "HIGH_JUMP_KICK", strike(EffectPalette.FIGHTING, Blow.KICK, 1.5, 1));
		add(sink, 137, "GLARE", beam(EffectPalette.GOLD, 0.8, Wiggle.SINE));
		add(sink, 138, "DREAM_EATER", stream(EffectPalette.PINK, 28, 20, 1.2, 4, true));
		add(sink, 139, "POISON_GAS", stream(EffectPalette.SLUDGE, 36, 32, 1.5, 3, true));
		add(sink, 140, "BARRAGE", shot(N, Shape.ORB, 0.8, 6));
		add(sink, 141, "LEECH_LIFE", stream(EffectPalette.BUG, 22, 12, 1.0, 4, false));
		add(sink, 142, "LOVELY_KISS", shot(EffectPalette.PINK, Shape.BUBBLE, 1.2, 3));
		add(sink, 143, "SKY_ATTACK", strike(EffectPalette.GOLD, Blow.PIERCE, 1.7, 1));
		add(sink, 144, "TRANSFORM", aura(EffectPalette.SILVER, 1, 1.3));
		add(sink, 145, "BUBBLE", shot(EffectPalette.WATER, Shape.BUBBLE, 0.8, 7));
		add(sink, 146, "DIZZY_PUNCH", strike(EffectPalette.PSYCHIC, Blow.PUNCH, 1.0, 3));
		add(sink, 147, "SPORE", stream(EffectPalette.GRASS, 30, 24, 1.1, 6, true));
		add(sink, 148, "FLASH", burst(N, 0, 1.1));
		add(sink, 149, "PSYWAVE", wave(EffectPalette.PSYCHIC, 5, 1.0));
		add(sink, 150, "SPLASH", aura(EffectPalette.WATER, 1, 0.7));
		add(sink, 151, "ACID_ARMOR", shield(EffectPalette.POISON, Style.DOME, 1.0));
		add(sink, 152, "CRABHAMMER", strike(EffectPalette.WATER, Blow.CRUSH, 1.4, 1));
		add(sink, 153, "EXPLOSION", burst(EffectPalette.FIRE, 16, 1.6));
		add(sink, 154, "FURY_SWIPES", strike(N, Blow.SLASH, 1.1, 4));
		add(sink, 155, "BONEMERANG", shot(EffectPalette.GROUND, Shape.NEEDLE, 1.5, 2));
		add(sink, 156, "REST", aura(EffectPalette.WATER, -1, 1.0));
		add(sink, 157, "ROCK_SLIDE", shot(EffectPalette.ROCK, Shape.ROCK, 1.0, 5));
		add(sink, 158, "HYPER_FANG", strike(N, Blow.BITE, 1.5, 1));
		add(sink, 159, "SHARPEN", aura(EffectPalette.STEEL, 1, 0.9));
		add(sink, 160, "CONVERSION", wave(N, 2, 1.0));
		add(sink, 161, "TRI_ATTACK", shot(EffectPalette.GOLD, Shape.ORB, 1.2, 3));
		add(sink, 162, "SUPER_FANG", strike(N, Blow.BITE, 1.7, 1));
		add(sink, 163, "SLASH", strike(N, Blow.SLASH, 1.4, 1));
		add(sink, 164, "SUBSTITUTE", shield(N, Style.RINGS, 1.0));
		add(sink, 165, "STRUGGLE", strike(N, Blow.PUNCH, 0.9, 1));
		add(sink, 166, "SKETCH", beam(EffectPalette.SILVER, 0.5, Wiggle.SINE));
		add(sink, 167, "TRIPLE_KICK", strike(EffectPalette.FIGHTING, Blow.KICK, 1.1, 3));
		add(sink, 168, "THIEF", strike(EffectPalette.DARK, Blow.SLASH, 1.0, 2));
		add(sink, 169, "SPIDER_WEB", stream(EffectPalette.STEEL, 30, 8, 0.7, 1, false));
		add(sink, 170, "MIND_READER", wave(EffectPalette.GHOST, 3, 0.9));
		add(sink, 171, "NIGHTMARE", stream(EffectPalette.GHOST, 30, 22, 1.3, 5, true));
		add(sink, 172, "FLAME_WHEEL", new FlameWheelEffect());
		add(sink, 173, "SNORE", wave(EffectPalette.SMOKE, 3, 1.2));
		add(sink, 174, "CURSE", aura(EffectPalette.GHOST, -1, 1.1));
		add(sink, 175, "FLAIL", strike(N, Blow.SLAM, 1.0, 3));
		add(sink, 176, "CONVERSION_2", wave(EffectPalette.WATER, 2, 1.0));
		add(sink, 177, "AEROBLAST", beam(EffectPalette.FLYING, 1.6, Wiggle.SINE));
		add(sink, 178, "COTTON_SPORE", stream(N, 34, 26, 1.0, 6, true));
		add(sink, 179, "REVERSAL", strike(EffectPalette.FIGHTING, Blow.PUNCH, 1.6, 1));
		add(sink, 180, "SPITE", aura(EffectPalette.DARK, -1, 1.0));
		add(sink, 181, "POWDER_SNOW", stream(EffectPalette.ICE, 28, 24, 0.9, 3, true));
		add(sink, 182, "PROTECT", shield(EffectPalette.GOLD, Style.DOME, 1.2));
		add(sink, 183, "MACH_PUNCH", strike(EffectPalette.FIGHTING, Blow.PUNCH, 0.9, 2));
		add(sink, 184, "SCARY_FACE", wave(EffectPalette.DARK, 3, 1.3));
		add(sink, 185, "FEINT_ATTACK", strike(EffectPalette.DARK, Blow.PIERCE, 1.0, 1));
		add(sink, 186, "SWEET_KISS", shot(EffectPalette.PINK, Shape.BUBBLE, 0.9, 2));
		add(sink, 187, "BELLY_DRUM", aura(EffectPalette.FIGHTING, 1, 1.3));
		add(sink, 188, "SLUDGE_BOMB", shot(EffectPalette.SLUDGE, Shape.ORB, 1.5, 1));
		add(sink, 189, "MUD_SLAP", shot(EffectPalette.GROUND, Shape.ORB, 0.9, 4));
		add(sink, 190, "OCTAZOOKA", shot(EffectPalette.SMOKE, Shape.ORB, 1.0, 3));
		add(sink, 191, "SPIKES", shot(EffectPalette.STEEL, Shape.NEEDLE, 1.2, 4));
		add(sink, 192, "ZAP_CANNON", shot(EffectPalette.ELECTRIC, Shape.ORB, 1.8, 1));
		add(sink, 193, "FORESIGHT", wave(EffectPalette.GOLD, 1, 1.4));
		add(sink, 194, "DESTINY_BOND", shield(EffectPalette.GHOST, Style.RINGS, 1.1));
		add(sink, 195, "PERISH_SONG", wave(EffectPalette.GHOST, 5, 1.6));
		add(sink, 196, "ICY_WIND", stream(EffectPalette.ICE, 40, 14, 1.2, 2, false));
		add(sink, 197, "DETECT", shield(EffectPalette.FIGHTING, Style.RINGS, 1.0));
		add(sink, 198, "BONE_RUSH", shot(EffectPalette.GROUND, Shape.NEEDLE, 1.3, 4));
		add(sink, 199, "LOCK_ON", wave(EffectPalette.FIRE, 2, 0.8));
		add(sink, 200, "OUTRAGE", strike(EffectPalette.DRAGON, Blow.CRUSH, 1.6, 3));
		add(sink, 221, "SACRED_FIRE", new SacredFireEffect());
	}
}
