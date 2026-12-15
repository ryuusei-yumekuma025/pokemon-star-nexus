package com.gameplay.battle.engine.event.effect.condition.counter;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.attribute.type.PokemonType;
import com.gameplay.data.masterdata.template.move.Move;

import java.util.function.Function;
import java.util.function.Predicate;

//	Đếm số lần dùng chiêu của người dùng chiêu, theo tổng và theo hệ của chiêu. Gọi một lần mỗi lần dùng chiêu (sự kiện AFTER_MOVE),
//	TRƯỚC khi đánh giá điều kiện của chính lần dùng đó.
//	countStatusMoves: có tính chiêu không gây sát thương (Charm, Misty Terrain...) không. Chiêu bị bỏ qua thì không đếm và cũng không làm đứt chuỗi
//	consecutive: true = chuỗi theo hệ, dùng một chiêu hệ khác thì số đếm của các hệ còn lại về 0; false = cộng dồn, xen kẽ thoải mái
public class MoveUseCounterUpdater {

	private final Function<Move, PokemonType> moveTypeOf;
	private final Predicate<Move> isDamaging;
	private final boolean countStatusMoves;
	private final boolean consecutive;

	public MoveUseCounterUpdater(Function<Move, PokemonType> moveTypeOf, Predicate<Move> isDamaging, boolean countStatusMoves, boolean consecutive) {
		this.moveTypeOf = moveTypeOf;
		this.isDamaging = isDamaging;
		this.countStatusMoves = countStatusMoves;
		this.consecutive = consecutive;
	}

	public void onMoveUsed(CounterBoard board, BattleUnit user, Move move) {
		if (!countStatusMoves && !isDamaging.test(move)) {
			return;
		}
		ConditionCounters counters = board.of(user);
		PokemonType type = moveTypeOf.apply(move);
		String qualifier = type == null ? ConditionCounters.TOTAL : type.name();

		if (consecutive) {
			for (String other : counters.qualifiers(CounterKind.MOVES_USED)) {
				if (!other.equals(ConditionCounters.TOTAL) && !other.equals(qualifier)) {
					counters.reset(CounterKind.MOVES_USED, other);
				}
			}
		}
		counters.increment(CounterKind.MOVES_USED);
		if (!qualifier.equals(ConditionCounters.TOTAL)) {
			counters.increment(CounterKind.MOVES_USED, qualifier);
		}
	}
}
