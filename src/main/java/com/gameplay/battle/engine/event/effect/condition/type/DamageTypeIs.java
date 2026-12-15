package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.data.masterdata.attribute.type.PokemonType;

//	Lần mất máu đang xét mang hệ này, từ bất kỳ nguồn nào (chiêu, trạng thái, sân, effect...)
public final class DamageTypeIs implements Condition {

	private final PokemonType type;

	public DamageTypeIs(PokemonType type) {
		this.type = type;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.damage() != null && context.damage().type() == type;
	}
}
