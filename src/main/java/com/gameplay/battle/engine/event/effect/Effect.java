package com.gameplay.battle.engine.event.effect;

import com.gameplay.battle.engine.event.BattleEvent;
import com.gameplay.battle.engine.event.EventScope;
import com.gameplay.battle.engine.event.effect.action.Action;
import com.gameplay.battle.engine.event.effect.condition.Condition;

import java.util.List;

//	Một effect = nghe một sự kiện (event) xảy ra với ai (scope), nếu điều kiện đúng và hết hồi thì chạy các action.
//	Bất biến, dùng chung cho mọi unit; trạng thái riêng của từng unit (cooldown, số lần dùng) nằm ngoài, ở EffectManager
public record Effect(String id, BattleEvent event, EventScope scope, Condition condition, CooldownSpec cooldown,
					 Lifetime lifetime, List<Action> actions) {

	public Effect {
		if (id == null || id.isBlank()) {
			throw new IllegalArgumentException("Effect thiếu id");
		}
		if (event == null || scope == null || condition == null || cooldown == null || lifetime == null) {
			throw new IllegalArgumentException("Effect " + id + " thiếu event/scope/condition/cooldown/lifetime");
		}
		if (actions == null || actions.isEmpty()) {
			throw new IllegalArgumentException("Effect " + id + " cần ít nhất một action");
		}
		actions = List.copyOf(actions);
	}

	//	Bản sao với điều kiện khác (dùng khi nguồn chứa effect muốn thêm điều kiện chung, vd. chỉ khi đang dùng đúng chiêu đó)
	public Effect withCondition(Condition newCondition) {
		return new Effect(id, event, scope, newCondition, cooldown, lifetime, actions);
	}
}
