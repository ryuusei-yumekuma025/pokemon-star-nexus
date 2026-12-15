package com.gameplay.battle.engine.event.effect.condition.counter;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

//	Số đếm và thời gian hồi của một unit; điều kiện chỉ đọc, việc đổi số do các updater / effect làm
//	Mỗi loại số đếm có một tổng (nhãn TOTAL) và có thể có thêm các nhãn phụ (vd. "FAIRY")
public class ConditionCounters {

	public static final String TOTAL = "";

	private final Map<CounterKind, Map<String, Integer>> values = new EnumMap<>(CounterKind.class);
	private final CooldownTracker cooldowns = new CooldownTracker();

	/*------------------------------------------------------------------------------------------------------------------
	.	Tổng																											*/

	public int get(CounterKind kind) {
		return get(kind, TOTAL);
	}

	public void increment(CounterKind kind) {
		increment(kind, TOTAL);
	}

	public void reset(CounterKind kind) {
		reset(kind, TOTAL);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Theo nhãn phụ																									*/

	public int get(CounterKind kind, String qualifier) {
		Map<String, Integer> byQualifier = values.get(kind);
		return byQualifier == null ? 0 : byQualifier.getOrDefault(qualifier, 0);
	}

	public void increment(CounterKind kind, String qualifier) {
		values.computeIfAbsent(kind, k -> new HashMap<>()).merge(qualifier, 1, Integer::sum);
	}

	public void reset(CounterKind kind, String qualifier) {
		Map<String, Integer> byQualifier = values.get(kind);
		if (byQualifier != null) {
			byQualifier.remove(qualifier);
		}
	}

	//	Các nhãn đang có số đếm (kể cả TOTAL); trả bản sao để duyệt và sửa không vướng nhau
	public List<String> qualifiers(CounterKind kind) {
		Map<String, Integer> byQualifier = values.get(kind);
		return byQualifier == null ? List.of() : new ArrayList<>(byQualifier.keySet());
	}

	public CooldownTracker cooldowns() {
		return cooldowns;
	}

	public void clear() {
		values.clear();
		cooldowns.clearAll();
	}
}
