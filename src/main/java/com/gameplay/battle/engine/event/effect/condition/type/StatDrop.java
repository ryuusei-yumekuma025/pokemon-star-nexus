package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.event.StatChange;
import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;

import java.util.HashSet;
import java.util.Set;

//	KHOẢNH KHẮC bị giảm: chỉ đúng ở lần giảm đang xét (sự kiện STAT_CHANGED), chỉ đếm các lần giảm trong hành động đó.
//	measure STAGES: tổng bậc bị giảm bất kể chỉ số.  measure STATS: số chỉ số bị giảm bất kể mấy bậc.
//	Số đếm phải rơi vào range; luôn cần ít nhất một lần giảm (range 0 cũng không khớp khi không có gì giảm)
//	Ví dụ: STAT_LOWERED = (STATS, atLeast 1); "đúng 1 chỉ số bị giảm" = (STATS, exactly 1); "giảm tổng >= 3 bậc" = (STAGES, atLeast 3)
public final class StatDrop implements Condition {

	private final StatMeasure measure;
	private final CountRange range;
	private final String onlyStat;

	//	onlyStat = null: tính mọi chỉ số; có tên thì chỉ tính chỉ số đó
	public StatDrop(StatMeasure measure, CountRange range, String onlyStat) {
		this.measure = measure;
		this.range = range;
		this.onlyStat = (onlyStat == null || onlyStat.isBlank()) ? null : onlyStat.trim().toUpperCase(java.util.Locale.ROOT);
	}

	@Override
	public boolean test(ConditionContext context) {
		int stages = 0;
		Set<String> stats = new HashSet<>();
		for (StatChange change : context.statChanges()) {
			if (!change.lowered() || (onlyStat != null && !onlyStat.equals(change.stat()))) {
				continue;
			}
			stages += -change.delta();
			stats.add(change.stat());
		}
		if (stats.isEmpty()) {
			return false;
		}
		return range.contains(measure == StatMeasure.STAGES ? stages : stats.size());
	}
}
