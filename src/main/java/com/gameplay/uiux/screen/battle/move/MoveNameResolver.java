package com.gameplay.uiux.screen.battle.move;

import com.gameplay.data.masterdata.template.move.Move;

import java.util.function.Function;

@FunctionalInterface
public interface MoveNameResolver {

	/*------------------------------------------------------------------------------------------------------------------
	.	Contract																										*/

	String nameOf(Move move, int rank);

	/*------------------------------------------------------------------------------------------------------------------
	.	Factory																											*/

	static MoveNameResolver ofMove(Function<Move, String> moveName) {
		return (move, rank) -> moveName.apply(move);
	}
}