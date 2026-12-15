package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.data.masterdata.template.move.Move;

import java.util.function.Predicate;

//	Chiêu đang xét có gây sát thương (false với chiêu trạng thái, hỗ trợ)
public final class MoveIsDamaging implements Condition {

	private final Predicate<Move> isDamaging;

	public MoveIsDamaging(Predicate<Move> isDamaging) {
		this.isDamaging = isDamaging;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.move() != null && isDamaging.test(context.move());
	}
}
