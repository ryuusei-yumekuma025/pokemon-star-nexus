package com.gameplay.battle.runner;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.List;

//	Một lần dùng Star Nexus (tuyệt kĩ) do controller chọn ở cửa sổ chen ngang: ai dùng, phase nào (1 Nova / 2 Asterism / 3 Constellation), lên ai
public record StarNexusPerform(BattleUnit user, int phase, List<BattleUnit> targets) {

	public StarNexusPerform {
		targets = (targets == null) ? List.of() : List.copyOf(targets);
	}
}