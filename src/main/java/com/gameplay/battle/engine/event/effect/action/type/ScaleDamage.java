package com.gameplay.battle.engine.event.effect.action.type;

import com.gameplay.battle.engine.event.effect.action.Action;
import com.gameplay.battle.engine.event.effect.action.ActionContext;

//	Nhân sát thương của hit đang xét với một hệ số (REDUCE_DAMAGE: 1 - phần giảm; INCREASE_DAMAGE: 1 + phần tăng)
public final class ScaleDamage implements Action {

	private final double factor;

	public ScaleDamage(double factor) {
		this.factor = factor;
	}

	@Override
	public void run(ActionContext context) {
		context.modifiers().multiplyDamage(factor);
	}
}
