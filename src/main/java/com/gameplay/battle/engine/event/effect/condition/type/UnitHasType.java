package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.attribute.type.PokemonType;

import java.util.function.BiPredicate;

//	Một unit trong sự kiện mang hệ này (Pokémon hai hệ: chỉ cần một trong hai khớp). Chọn unit nào bằng Role
public final class UnitHasType implements Condition {

	public enum Role {
		OWNER,											//	Chủ effect
		SOURCE,											//	Kẻ gây ra sự kiện (người đánh)
		TARGET											//	Mục tiêu của sự kiện
	}

	private final Role role;
	private final PokemonType type;
	private final BiPredicate<BattleUnit, PokemonType> hasType;

	public UnitHasType(Role role, PokemonType type, BiPredicate<BattleUnit, PokemonType> hasType) {
		this.role = role;
		this.type = type;
		this.hasType = hasType;
	}

	@Override
	public boolean test(ConditionContext context) {
		BattleUnit unit = switch (role) {
			case OWNER -> context.owner();
			case SOURCE -> context.source();
			case TARGET -> context.target();
		};
		return unit != null && hasType.test(unit, type);
	}
}
