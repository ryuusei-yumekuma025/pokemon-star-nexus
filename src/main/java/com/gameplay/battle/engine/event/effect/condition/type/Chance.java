package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;

import java.util.Random;

//	Xác suất 0..1; Random truyền từ ngoài vào để test được (seed cố định)
public final class Chance implements Condition {

	private final double probability;
	private final Random random;

	public Chance(double probability, Random random) {
		this.probability = probability;
		this.random = random;
	}

	@Override
	public boolean test(ConditionContext context) {
		return random.nextDouble() < probability;
	}
}
