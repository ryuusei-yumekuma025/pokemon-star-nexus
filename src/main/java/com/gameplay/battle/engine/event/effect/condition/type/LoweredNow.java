package com.gameplay.battle.engine.event.effect.condition.type;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.effect.condition.Condition;
import com.gameplay.battle.engine.event.effect.condition.ConditionContext;

import java.util.function.ToIntFunction;

//	TRẠNG THÁI hiện tại của chủ effect: đang bị giảm bao nhiêu (bậc < 0), kiểm tra được ở bất kỳ sự kiện nào.
//	Chỉ số đã hồi lại thì không còn tính. Khác StatDrop: cái đó chỉ đúng ở khoảnh khắc vừa bị giảm
//	measure STAGES: tổng bậc đang bị giảm.  measure STATS: số chỉ số đang bị giảm
public final class LoweredNow implements Condition {

	private final StatMeasure measure;
	private final CountRange range;
	private final ToIntFunction<BattleUnit> loweredStages;
	private final ToIntFunction<BattleUnit> loweredStats;

	public LoweredNow(StatMeasure measure, CountRange range, ToIntFunction<BattleUnit> loweredStages,
					  ToIntFunction<BattleUnit> loweredStats) {
		this.measure = measure;
		this.range = range;
		this.loweredStages = loweredStages;
		this.loweredStats = loweredStats;
	}

	@Override
	public boolean test(ConditionContext context) {
		if (context.owner() == null) {
			return false;
		}
		ToIntFunction<BattleUnit> reader = measure == StatMeasure.STAGES ? loweredStages : loweredStats;
		return range.contains(reader.applyAsInt(context.owner()));
	}
}
