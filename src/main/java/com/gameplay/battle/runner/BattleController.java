package com.gameplay.battle.runner;

import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.turn.action.MoveMasteryRankSelection;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.combat.CombatMove;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;

import java.util.List;

public interface BattleController {
	Move chooseMove(BattleTurn turn);

	List<BattleUnit> chooseTarget(BattleTurn turn, Move move);

	default int chooseMasteryRank(BattleTurn turn, CombatMove move) {
		return MoveMasteryRankSelection.MIN_MASTERY_RANK;
	}

	//	Cửa sổ chen ngang (STANDBY của đối thủ, hoặc END của bất kỳ lượt nào): có dùng tuyệt kĩ không? null = không (hỏi lại cho tới khi trả null). Không được chờ
	default StarNexusPerform chooseStarNexus(BattleTurn turn) {
		return null;
	}

	//	Unit dùng Star Nexus move ở STANDBY của chính mình (mặc định là chủ lượt; người chơi có thể cho đồng đội dùng)
	default BattleUnit chooseStarNexusUser(BattleTurn turn, StarNexusMove move) {
		return turn.getBattleUnit();
	}

	//	Phase khi dùng một Star Nexus move: 1 Nova, 2 Asterism, 3 Constellation
	default int chooseStarNexusPhase(BattleTurn turn, StarNexusMove move) {
		return 1;
	}
}