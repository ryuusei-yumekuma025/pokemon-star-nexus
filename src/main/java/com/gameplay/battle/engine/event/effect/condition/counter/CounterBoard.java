package com.gameplay.battle.engine.event.effect.condition.counter;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.IdentityHashMap;
import java.util.Map;

//	Bảng số đếm của cả trận, tra theo unit (không phải sửa BattleUnit). Một trận dùng một bảng
public class CounterBoard {

	private final Map<BattleUnit, ConditionCounters> counters = new IdentityHashMap<>();

	public ConditionCounters of(BattleUnit unit) {
		return counters.computeIfAbsent(unit, u -> new ConditionCounters());
	}

	//	Unit gục hoặc vào sân lại: xoá số đếm và thời gian hồi để chuỗi không sống lại
	public void clear(BattleUnit unit) {
		counters.remove(unit);
	}

	//	Bắt đầu trận mới
	public void clearAll() {
		counters.clear();
	}
}
