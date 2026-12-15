package com.gameplay.battle.engine.event.effect.condition.unlock;

import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;
import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//	Điều kiện mở khoá của từng resonance move: mỗi move một điều kiện, dùng cho mọi rank (MoveMasteryRank không có điều kiện mở)
public class ResonanceUnlockChecker {

	private final Map<String, Condition> conditions = new LinkedHashMap<>();

	public ResonanceUnlockChecker register(String moveId, Condition condition) {
		if (conditions.containsKey(moveId)) {
			throw new IllegalArgumentException("Resonance move đã có điều kiện mở: " + moveId);
		}
		conditions.put(moveId, condition);
		return this;
	}

	public boolean has(String moveId) {
		return conditions.containsKey(moveId);
	}

	//	Move chưa đăng ký điều kiện là lỗi dữ liệu, không âm thầm coi là mở hay khoá
	public boolean isUnlocked(String moveId, int starResonanceRank, int level, BattleUnit owner) {
		Condition condition = conditions.get(moveId);
		if (condition == null) {
			throw new IllegalArgumentException("Resonance move chưa có điều kiện mở: " + moveId);
		}
		return condition.test(ConditionContext.forUnlock(starResonanceRank, level, owner));
	}

	public List<String> unlockedMoves(int starResonanceRank, int level, BattleUnit owner) {
		List<String> result = new ArrayList<>();
		ConditionContext context = ConditionContext.forUnlock(starResonanceRank, level, owner);
		for (Map.Entry<String, Condition> entry : conditions.entrySet()) {
			if (entry.getValue().test(context)) {
				result.add(entry.getKey());
			}
		}
		return result;
	}
}
