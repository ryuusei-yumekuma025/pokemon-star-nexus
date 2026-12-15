package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.data.masterdata.attribute.battle.StatusCondition;

//	Mục tiêu đang có trạng thái này (bỏng, độc, ngủ...)
public final class TargetHasStatus implements Condition {

	private final StatusCondition status;

	public TargetHasStatus(StatusCondition status) {
		this.status = status;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.target() != null && context.target().getPartnerPokemon().getStatusCondition() == status;
	}
}
