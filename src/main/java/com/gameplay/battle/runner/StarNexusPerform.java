package com.gameplay.battle.runner;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.List;

public record StarNexusPerform(BattleUnit user, int phase, List<BattleUnit> targets) {

	public StarNexusPerform {
		targets = (targets == null) ? List.of() : List.copyOf(targets);
	}
}