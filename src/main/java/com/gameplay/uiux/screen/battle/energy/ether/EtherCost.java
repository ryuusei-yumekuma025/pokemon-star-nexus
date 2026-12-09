package com.gameplay.uiux.screen.battle.energy.ether;

import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.combat.CombatMove;
import com.gameplay.data.masterdata.template.move.tactic.TacticMove;

public final class EtherCost {

	private EtherCost() {
	}

	public static int of(BattleTurn turn, Move move) {
		if (turn == null) {
			return 0;
		}
		return switch (move) {
			case CombatMove combatMove -> combatMove.getSyncEtherCost(turn.getMasteryRank(combatMove));
			case TacticMove tacticMove -> tacticMove.getSyncEtherCost();
			case null, default -> 0;
		};
	}
}