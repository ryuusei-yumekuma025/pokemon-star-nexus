package com.gameplay.battle.engine.event.effect.action.type;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.effect.action.Action;
import com.gameplay.battle.engine.event.effect.action.ActionContext;
import com.gameplay.battle.engine.event.effect.action.ActionTarget;

import java.util.Locale;

//	Đổi bậc một chỉ số của đối tượng (stages âm là giảm). Không có đối tượng trong sự kiện này thì bỏ qua
public final class ChangeStat implements Action {

	private final ActionTarget target;
	private final String stat;
	private final int stages;

	public ChangeStat(ActionTarget target, String stat, int stages) {
		this.target = target;
		this.stat = stat.trim().toUpperCase(Locale.ROOT);
		this.stages = stages;
	}

	@Override
	public void run(ActionContext context) {
		BattleUnit unit = target.resolve(context.event(), context.owner());
		if (unit != null) {
			context.gateway().changeStat(unit, stat, stages);
		}
	}
}
