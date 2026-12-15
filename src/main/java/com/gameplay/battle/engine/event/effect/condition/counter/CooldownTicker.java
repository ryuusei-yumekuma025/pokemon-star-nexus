package com.gameplay.battle.engine.event.effect.condition.counter;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.Collection;

//	Giảm cooldown kiểu TURNS và ROUNDS. Cooldown kiểu HITS do HitCounterUpdater lo
public class CooldownTicker {

	//	Gọi khi lượt của unit kết thúc (chỉ giảm của chính unit đó)
	public void onTurnEnd(CounterBoard board, BattleUnit unit) {
		board.of(unit).cooldowns().tick(CooldownUnit.TURNS, 1);
	}

	//	Gọi khi hết một vòng của cả trận, truyền các unit còn trong trận
	public void onRoundEnd(CounterBoard board, Collection<BattleUnit> units) {
		for (BattleUnit unit : units) {
			board.of(unit).cooldowns().tick(CooldownUnit.ROUNDS, 1);
		}
	}
}
