package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;

//	Hit đang xét có trúng (không trượt)
public final class HitLanded implements Condition {

	@Override
	public boolean test(ConditionContext context) {
		return context.hit() != null && !context.hit().isMiss();
	}
}
