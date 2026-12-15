package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.battle.engine.entity.turn.BattleTurn;

import java.util.function.ToIntFunction;

//	Lượt hiện tại là bội của n (n = 3: lượt 3, 6, 9...)
//	turnNumberOf: cách lấy số thứ tự lượt (bắt đầu từ 1) từ BattleTurn, truyền từ chỗ đăng ký
public final class TurnMultipleOf implements Condition {

	private final int n;
	private final ToIntFunction<BattleTurn> turnNumberOf;

	public TurnMultipleOf(int n, ToIntFunction<BattleTurn> turnNumberOf) {
		if (n <= 0) {
			throw new IllegalArgumentException("n phải lớn hơn 0: " + n);
		}
		this.n = n;
		this.turnNumberOf = turnNumberOf;
	}

	@Override
	public boolean test(ConditionContext context) {
		if (context.turn() == null) {
			return false;
		}
		int number = turnNumberOf.applyAsInt(context.turn());
		return number > 0 && number % n == 0;
	}
}
