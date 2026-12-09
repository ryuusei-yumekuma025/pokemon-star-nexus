package com.gameplay.battle.engine.entity.turn.action;

import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;

import java.util.List;

@FunctionalInterface
public interface MoveExecutor {
	void execute(BattleTurn turn, Move move, List<BattleUnit> targets);

	default void executeStarNexus(BattleTurn turn, BattleUnit user, StarNexusMove move, int phase, List<BattleUnit> targets) {
	}
}