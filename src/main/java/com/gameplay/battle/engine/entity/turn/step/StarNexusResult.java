package com.gameplay.battle.engine.entity.turn.step;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;

import java.util.List;

public record StarNexusResult(BattleUnit user, StarNexusMove move, int phase, List<MoveHitResult> hits) {

	public StarNexusResult {
		hits = (hits == null) ? List.of() : List.copyOf(hits);
	}
}