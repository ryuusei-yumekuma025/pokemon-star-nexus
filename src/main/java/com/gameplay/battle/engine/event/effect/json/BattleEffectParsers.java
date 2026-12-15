package com.gameplay.battle.engine.event.effect.json;

import com.gameplay.battle.engine.event.effect.action.StandardActions;
import com.gameplay.battle.engine.event.effect.condition.GameAccessors;
import com.gameplay.battle.engine.event.effect.condition.StandardConditions;
import com.gameplay.battle.engine.event.effect.condition.StatAccessors;
import com.gameplay.data.masterdata.attribute.move.MoveCategory;
import com.gameplay.data.masterdata.attribute.stat.StatType;

import java.util.Random;

//	Dựng EffectParser nối với dữ liệu thật của game (BattleUnit, BattlePokemon, StatStageTracker...). Chỗ duy nhất biết cách đọc dữ liệu game
//	cho phần condition, nên đổi cách game lưu dữ liệu thì chỉ sửa ở đây
public final class BattleEffectParsers {

	private BattleEffectParsers() {
	}

	public static EffectParser standard() {
		return new EffectParser(new ConditionParser(StandardConditions.create(gameAccessors(), statAccessors())), StandardActions.create());
	}

	public static GameAccessors gameAccessors() {
		return new GameAccessors(
				unit -> unit.getPartnerPokemon().getHPPercentage(),
				//	BattleTurn chưa có số thứ tự lượt: điều kiện TURN_MULTIPLE_OF sẽ báo lỗi rõ ràng khi chạy, không trả số sai âm thầm
				turn -> {
					throw new UnsupportedOperationException("BattleTurn chưa có số thứ tự lượt (cần cho TURN_MULTIPLE_OF)");
				},
				move -> move.getMoveType(),
				(unit, type) -> unit.getPartnerPokemon().hasType(type),
				move -> move.getMoveCategory() != MoveCategory.STATUS,
				new Random());
	}

	public static StatAccessors statAccessors() {
		return new StatAccessors(
				unit -> {
					int total = 0;
					for (StatType statType : StatType.values()) {
						total += Math.max(0, -unit.getPartnerPokemon().getStatTracker().getStatStageTracker().getStatStage(statType));
					}
					return total;
				},
				unit -> {
					int count = 0;
					for (StatType statType : StatType.values()) {
						if (unit.getPartnerPokemon().getStatTracker().getStatStageTracker().getStatStage(statType) < 0) {
							count++;
						}
					}
					return count;
				});
	}
}
