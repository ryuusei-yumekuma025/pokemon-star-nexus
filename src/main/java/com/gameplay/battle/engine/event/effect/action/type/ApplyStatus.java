package com.gameplay.battle.engine.event.effect.action.type;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.effect.action.Action;
import com.gameplay.battle.engine.event.effect.action.ActionContext;
import com.gameplay.battle.engine.event.effect.action.ActionTarget;

import java.util.Locale;

//	Gây một trạng thái lên đối tượng
public final class ApplyStatus implements Action {

	private final ActionTarget target;
	private final String status;

	public ApplyStatus(ActionTarget target, String status) {
		this.target = target;
		this.status = status.trim().toUpperCase(Locale.ROOT);
	}

	@Override
	public void run(ActionContext context) {
		BattleUnit unit = target.resolve(context.event(), context.owner());
		if (unit != null) {
			context.gateway().applyStatus(unit, status);
		}
	}
}
