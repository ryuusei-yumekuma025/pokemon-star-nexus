package com.gameplay.battle.engine.event.effect;

import com.gameplay.battle.engine.event.effect.condition.counter.CooldownUnit;

//	Thời gian hồi sau mỗi lần effect kích hoạt: amount theo đơn vị TURNS (lượt của chủ), HITS (số hit chủ trúng), ROUNDS (vòng)
public record CooldownSpec(CooldownUnit unit, int amount) {

	public static final CooldownSpec NONE = new CooldownSpec(CooldownUnit.TURNS, 0);

	public CooldownSpec {
		if (unit == null) {
			throw new IllegalArgumentException("Cooldown thiếu unit");
		}
		if (amount < 0) {
			throw new IllegalArgumentException("Cooldown amount không được âm: " + amount);
		}
	}

	public boolean isNone() {
		return amount == 0;
	}
}
