package com.gameplay.battle.engine.event;

import com.gameplay.battle.engine.entity.unit.BattlePokemon;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.effect.action.ActionGateway;
import com.gameplay.data.masterdata.attribute.battle.StatusCondition;
import com.gameplay.data.masterdata.attribute.stat.StatType;

//	Nối action của effect vào dữ liệu thật của BattleUnit / BattlePokemon. Chỗ duy nhất action chạm vào engine
public class BattleActionGateway implements ActionGateway {

	@Override
	public void changeStat(BattleUnit unit, String stat, int stages) {
		unit.getPartnerPokemon().getStatTracker().getStatStageTracker().modifyStat(StatType.valueOf(stat), stages);
	}

	@Override
	public void heal(BattleUnit unit, double ratioOfMaxHp) {
		BattlePokemon pokemon = unit.getPartnerPokemon();
		int amount = (int) Math.ceil(pokemon.getMaxHP() * ratioOfMaxHp);
		pokemon.restoreHP(amount);
	}

	@Override
	public void applyStatus(BattleUnit unit, String status) {
		unit.getPartnerPokemon().applyStatusCondition(StatusCondition.valueOf(status));
	}
}
