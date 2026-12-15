package com.gameplay.battle.engine.event.effect.action.type;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.effect.action.Action;
import com.gameplay.battle.engine.event.effect.action.ActionContext;
import com.gameplay.battle.engine.event.effect.action.ActionTarget;

//	Hồi máu cho đối tượng theo tỉ lệ HP tối đa
public final class Heal implements Action {

	private final ActionTarget target;
	private final double ratio;

	public Heal(ActionTarget target, double ratio) {
		this.target = target;
		this.ratio = ratio;
	}

	@Override
	public void run(ActionContext context) {
		BattleUnit unit = target.resolve(context.event(), context.owner());
		if (unit != null) {
			context.gateway().heal(unit, ratio);
		}
	}
}
