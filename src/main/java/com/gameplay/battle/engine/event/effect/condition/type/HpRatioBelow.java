package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.function.ToDoubleFunction;

//	HP của chủ effect dưới tỉ lệ này (0..1)
public final class HpRatioBelow implements Condition {

	private final double ratio;
	private final ToDoubleFunction<BattleUnit> hpRatioOf;

	public HpRatioBelow(double ratio, ToDoubleFunction<BattleUnit> hpRatioOf) {
		this.ratio = ratio;
		this.hpRatioOf = hpRatioOf;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.owner() != null && hpRatioOf.applyAsDouble(context.owner()) < ratio;
	}
}
