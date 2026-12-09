package com.gameplay.battle.engine.entity.turn.action;

import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;

import java.util.List;

@FunctionalInterface
public interface MoveExecutor {
	void execute(BattleTurn turn, Move move, List<BattleUnit> targets);

	//	Star Nexus (ultimate) do user dùng (có thể không phải chủ lượt) ở phase 1 / 2 / 3; mặc định không làm gì để executor cũ vẫn dùng được
	default void executeStarNexus(BattleTurn turn, BattleUnit user, StarNexusMove move, int phase, List<BattleUnit> targets) {
	}
}