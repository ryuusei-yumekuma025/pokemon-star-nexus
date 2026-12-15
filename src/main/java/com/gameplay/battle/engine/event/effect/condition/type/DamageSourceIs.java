package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.battle.engine.event.DamageSource;

//	Lần mất máu đang xét đến từ nguồn này (MOVE_HIT = đòn từ chiêu, các nguồn còn lại là sát thương phụ)
public final class DamageSourceIs implements Condition {

	private final DamageSource source;

	public DamageSourceIs(DamageSource source) {
		this.source = source;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.damage() != null && context.damage().source() == source;
	}
}
