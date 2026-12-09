package com.gameplay.battle.runner;

import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.turn.step.TurnStep;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.tactic.TacticMove;

import java.util.List;

public interface TurnPacer {

	default void pause(BattleTurn turn, TurnStep step) {
	}

	default void beforeMove(BattleTurn turn) {
	}

	default void beforeTacticMove(BattleTurn turn, TacticMove move) {
	}

	default void beforeStarNexus(BattleTurn turn, BattleUnit user, int phase, List<BattleUnit> targets) {
	}

	default void afterMove(BattleTurn turn) {
	}
}