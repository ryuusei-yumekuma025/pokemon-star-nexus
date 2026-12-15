package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.function.ToDoubleFunction;

//	HP của chủ effect đạt ít nhất tỉ lệ này (0..1). Full HP = HpRatioAtLeast(1.0, hpRatioOf)
//	hpRatioOf: cách lấy tỉ lệ HP (hiện / tối đa) từ unit, truyền từ chỗ đăng ký để điều kiện không phụ thuộc cách BattleUnit lưu HP
public final class HpRatioAtLeast implements Condition {

	private static final double EPSILON = 1e-9;

	private final double ratio;
	private final ToDoubleFunction<BattleUnit> hpRatioOf;

	public HpRatioAtLeast(double ratio, ToDoubleFunction<BattleUnit> hpRatioOf) {
		this.ratio = ratio;
		this.hpRatioOf = hpRatioOf;
	}

	public static HpRatioAtLeast fullHp(ToDoubleFunction<BattleUnit> hpRatioOf) {
		return new HpRatioAtLeast(1.0, hpRatioOf);
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.owner() != null && hpRatioOf.applyAsDouble(context.owner()) >= ratio - EPSILON;
	}
}
