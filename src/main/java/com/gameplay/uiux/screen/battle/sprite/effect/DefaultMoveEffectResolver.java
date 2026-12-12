package com.gameplay.uiux.screen.battle.sprite.effect;

import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.uiux.screen.battle.sprite.effect.catalog.Gen1MoveEffects;
import com.gameplay.uiux.screen.battle.sprite.effect.catalog.Gen2MoveEffects;
import com.gameplay.uiux.screen.battle.sprite.effect.move.EarthquakeEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.move.EnergyBallEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.move.EruptionEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.move.LightScreenEffect;
import com.gameplay.uiux.screen.battle.sprite.effect.move.ThunderboltEffect;

import java.util.HashMap;
import java.util.Map;

public class DefaultMoveEffectResolver implements MoveEffectResolver {

	private static final boolean FORCE_FOR_ALL_MOVES = true;							//	TẠM THỜI để kiểm tra: mọi chiêu đều dùng hiệu ứng Eruption (loại trừ lỗi nhận id chiêu). Tắt (false) khi đã chạy đúng
	private static final int ERUPTION = 284;											//	Số chiêu Eruption (id pm_000284)
	private static final int EARTHQUAKE = 89;										//	Số chiêu Earthquake (id pm_000089)
	private static final int ENERGY_BALL = 412;									//	Số chiêu Energy Ball (id pm_000412)
	private static final int LIGHT_SCREEN = 113;									//	Số chiêu Light Screen (id pm_000113)
	private static final int THUNDERBOLT = 85;										//	Số chiêu Thunderbolt (id pm_000085)

	private final Map<String, MoveEffect> effects = new HashMap<>();

	public DefaultMoveEffectResolver() {
		Gen1MoveEffects.registerAll(this::register);
		Gen2MoveEffects.registerAll(this::register);									//	Chiêu 101-200 (trừ Light Screen, đăng ký riêng bên dưới)
		register(new EruptionEffect(), MoveIds.pokemonMove(ERUPTION), "ERUPTION");					//	Khai cả id (pm_%06d) lẫn mã chiêu: getMoveId() trả dạng nào cũng khớp
		register(new ThunderboltEffect(), MoveIds.pokemonMove(THUNDERBOLT), "THUNDERBOLT");
		register(new EnergyBallEffect(), MoveIds.pokemonMove(ENERGY_BALL), "ENERGY_BALL", "ENERGYBALL");
		register(new EarthquakeEffect(), MoveIds.pokemonMove(EARTHQUAKE), "EARTHQUAKE");
		register(new LightScreenEffect(), MoveIds.pokemonMove(LIGHT_SCREEN), "LIGHT_SCREEN");
	}

	public void register(MoveEffect effect, String... moveIds) {
		for (String moveId : moveIds) {
			register(moveId, effect);
		}
	}

	public void register(String moveId, MoveEffect effect) {
		effects.put(MoveIds.normalize(moveId), effect);
	}

	@Override
	public MoveEffect effectOf(Move move) {
		if (move == null) {
			return null;
		}

		MoveEffect effect = effects.get(MoveIds.of(move));
		return (effect == null && FORCE_FOR_ALL_MOVES) ? effects.get(MoveIds.normalize(MoveIds.pokemonMove(ERUPTION))) : effect;
	}
}