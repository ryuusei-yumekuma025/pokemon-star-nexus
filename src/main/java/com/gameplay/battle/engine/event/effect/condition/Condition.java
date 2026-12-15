package com.gameplay.battle.engine.event.effect.condition;

import java.util.Objects;

//	Một loại điều kiện duy nhất cho cả mở khoá chiêu lẫn tự kích hoạt effect: cùng nhận ConditionContext nên điều kiện nào cũng dùng chung được
@FunctionalInterface
public interface Condition {

	public boolean test(ConditionContext context);

	/*------------------------------------------------------------------------------------------------------------------
	.	Combinators																										*/

	public default Condition and(Condition other) {
		Objects.requireNonNull(other);
		return context -> test(context) && other.test(context);
	}

	public default Condition or(Condition other) {
		Objects.requireNonNull(other);
		return context -> test(context) || other.test(context);
	}

	public default Condition negate() {
		return context -> !test(context);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Factory methods																									*/

	public static Condition always() {
		return context -> true;
	}

	public static Condition never() {
		return context -> false;
	}
}
