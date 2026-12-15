package com.gameplay.battle.engine.event.effect.condition.counter;

import com.gameplay.battle.engine.entity.turn.step.MoveHitResult;
import com.gameplay.battle.engine.entity.unit.BattleUnit;

//	Cập nhật số hit của người ra đòn và giảm cooldown kiểu HITS. Phải chạy TRƯỚC khi đánh giá điều kiện của cùng hit đó
public class HitCounterUpdater {

	//	Gọi với từng MoveHitResult của người ra đòn, đúng thứ tự
	public void onHit(CounterBoard board, BattleUnit attacker, MoveHitResult result) {
		if (result.isMiss()) {
			return;													//	Trượt: không tính hit, cũng không đứt chuỗi
		}
		ConditionCounters counters = board.of(attacker);
		counters.increment(CounterKind.HITS_LANDED);
		counters.cooldowns().tick(CooldownUnit.HITS, 1);
	}
}
