package com.gameplay.battle.engine.entity.turn.step;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;

import java.util.List;

//	Kết quả một lần dùng Star Nexus move (tuyệt kĩ): người dùng, move, phase (1 Nova / 2 Asterism / 3 Constellation) và các lần trúng
public record StarNexusResult(BattleUnit user, StarNexusMove move, int phase, List<MoveHitResult> hits) {

	public StarNexusResult {
		hits = (hits == null) ? List.of() : List.copyOf(hits);
	}
}