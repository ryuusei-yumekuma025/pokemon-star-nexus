package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;

//	Rank cộng hưởng của star partner đạt ít nhất giá trị này
public final class StarResonanceRankAtLeast implements Condition {

	private final int rank;

	public StarResonanceRankAtLeast(int rank) {
		this.rank = rank;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.starResonanceRank() >= rank;
	}
}
