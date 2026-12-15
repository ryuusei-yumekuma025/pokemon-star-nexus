package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.battle.engine.event.effect.condition.counter.ConditionCounters;
import com.gameplay.battle.engine.event.effect.condition.counter.CounterKind;

//	Đã dùng đủ required lần chiêu kể từ lần reset gần nhất. qualifier = hệ của chiêu (vd. "FAIRY"), TOTAL = mọi hệ
public final class MovesUsed implements Condition {

	private final int required;
	private final String qualifier;

	public MovesUsed(int required, String qualifier) {
		this.required = required;
		this.qualifier = qualifier;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.counters() != null && context.counters().get(CounterKind.MOVES_USED, qualifier) >= required;
	}
}
