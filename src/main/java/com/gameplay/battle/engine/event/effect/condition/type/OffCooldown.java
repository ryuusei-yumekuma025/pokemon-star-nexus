package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;

//	Effect này đã hồi xong (hoặc chưa từng dùng). Không có bảng số đếm nghĩa là chưa có gì đang hồi, nên coi là sẵn sàng
public final class OffCooldown implements Condition {

	private final String effectId;

	public OffCooldown(String effectId) {
		this.effectId = effectId;
	}

	@Override
	public boolean test(ConditionContext context) {
		return context.counters() == null || context.counters().cooldowns().isReady(effectId);
	}
}
