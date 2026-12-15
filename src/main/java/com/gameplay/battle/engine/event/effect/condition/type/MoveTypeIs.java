package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.data.masterdata.attribute.type.PokemonType;
import com.gameplay.data.masterdata.template.move.Move;

import java.util.function.Function;

//	Chiêu đang xét có hệ này. Chiêu là chiêu chủ effect vừa dùng, hoặc chiêu đang đánh vào chủ effect (tuỳ sự kiện)
public final class MoveTypeIs implements Condition {

	private final PokemonType type;
	private final Function<Move, PokemonType> moveTypeOf;

	public MoveTypeIs(PokemonType type, Function<Move, PokemonType> moveTypeOf) {
		this.type = type;
		this.moveTypeOf = moveTypeOf;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.move() != null && moveTypeOf.apply(context.move()) == type;
	}
}
