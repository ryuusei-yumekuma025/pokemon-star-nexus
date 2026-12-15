package com.gameplay.battle.engine.event.effect.condition.counter;

import java.util.HashMap;
import java.util.Map;

//	Thời gian hồi của từng effect (theo id) của MỘT unit. Effect dùng xong thì start(), mỗi sự kiện tương ứng thì tick()
public class CooldownTracker {

	private static final class State {
		private final CooldownUnit unit;
		private int remaining;

		private State(CooldownUnit unit, int remaining) {
			this.unit = unit;
			this.remaining = remaining;
		}
	}

	private final Map<String, State> states = new HashMap<>();

	//	amount <= 0: không có hồi (xoá trạng thái cũ nếu có)
	public void start(String effectId, CooldownUnit unit, int amount) {
		if (amount <= 0) {
			states.remove(effectId);
			return;
		}
		states.put(effectId, new State(unit, amount));
	}

	public int remaining(String effectId) {
		State state = states.get(effectId);
		return state == null ? 0 : state.remaining;
	}

	public boolean isReady(String effectId) {
		return remaining(effectId) == 0;
	}

	//	Giảm mọi cooldown cùng đơn vị đi amount; về 0 thì bỏ khỏi bảng
	public void tick(CooldownUnit unit, int amount) {
		states.values().removeIf(state -> {
			if (state.unit == unit) {
				state.remaining = Math.max(0, state.remaining - amount);
			}
			return state.remaining == 0;
		});
	}

	public void clear(String effectId) {
		states.remove(effectId);
	}

	public void clearAll() {
		states.clear();
	}
}
