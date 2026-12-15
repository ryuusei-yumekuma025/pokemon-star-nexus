package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;

public final class LevelAtLeast implements Condition {

	private final int level;

	public LevelAtLeast(int level) {
		this.level = level;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.level() >= level;
	}
}
