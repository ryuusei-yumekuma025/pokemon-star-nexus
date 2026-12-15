package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.battle.engine.event.effect.condition.counter.CounterKind;

//	Đã trúng đủ required hit (kể từ lần reset gần nhất); trượt không tính và không đứt chuỗi
public final class HitsLanded implements Condition {

	private final int required;

	public HitsLanded(int required) {
		this.required = required;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.counters() != null && context.counters().get(CounterKind.HITS_LANDED) >= required;
	}
}
