package com.gameplay.battle.engine.event.effect.condition;

import com.gameplay.battle.engine.event.effect.condition.counter.ConditionCounters;
import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.turn.step.MoveHitResult;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.BattleEvent;
import com.gameplay.battle.engine.event.DamageInfo;
import com.gameplay.battle.engine.event.EventContext;
import com.gameplay.battle.engine.event.StatChange;
import com.gameplay.data.masterdata.template.move.Move;

import java.util.List;

//	Mọi thứ điều kiện có thể hỏi, gom một chỗ. Trường chưa có ở thời điểm đó thì null (hoặc 0 với số): điều kiện tự kiểm tra, thiếu thì trả false.
//	Mở khoá chiêu: chỉ có starResonanceRank, level (và owner nếu có). Trong trận: có thêm event, source, target, move, hit, damage, turn, counters
//	starResonanceRank là rank cộng hưởng của star partner, không phải MoveMasteryRank
//	moveRank: bậc thành thạo của chiêu đang dùng (0 = không rõ)
//	statChanges: các lần đổi bậc chỉ số của hành động đang xét (sự kiện STAT_CHANGED), thường rỗng
//	damage: lần mất máu đang xét (sự kiện BEFORE_DAMAGED / AFTER_DAMAGED), gồm cả sát thương phụ không có chiêu
public record ConditionContext(int starResonanceRank, int level, BattleEvent event, BattleUnit owner, BattleUnit source,
							   BattleUnit target, Move move, MoveHitResult hit, DamageInfo damage, BattleTurn turn,
							   ConditionCounters counters, List<StatChange> statChanges, int moveRank) {

	//	Các hàm tạo cũ (thiếu statChanges / moveRank) giữ để code đang gọi không phải sửa
	public ConditionContext(int starResonanceRank, int level, BattleEvent event, BattleUnit owner, BattleUnit source,
							BattleUnit target, Move move, MoveHitResult hit, DamageInfo damage, BattleTurn turn,
							ConditionCounters counters, List<StatChange> statChanges) {
		this(starResonanceRank, level, event, owner, source, target, move, hit, damage, turn, counters, statChanges, 0);
	}

	public ConditionContext(int starResonanceRank, int level, BattleEvent event, BattleUnit owner, BattleUnit source,
							BattleUnit target, Move move, MoveHitResult hit, DamageInfo damage, BattleTurn turn,
							ConditionCounters counters) {
		this(starResonanceRank, level, event, owner, source, target, move, hit, damage, turn, counters, List.of(), 0);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Factory methods																									*/

	public static ConditionContext forUnlock(int starResonanceRank, int level, BattleUnit owner) {
		return new ConditionContext(starResonanceRank, level, null, owner, null, null, null, null, null, null, null);
	}

	public static ConditionContext forBattle(BattleEvent event, BattleUnit owner, BattleUnit source, BattleUnit target,
											 Move move, MoveHitResult hit, BattleTurn turn, ConditionCounters counters) {
		return new ConditionContext(0, 0, event, owner, source, target, move, hit, null, turn, counters);
	}

	public static ConditionContext forDamage(BattleEvent event, BattleUnit owner, BattleUnit source, BattleUnit target,
											 DamageInfo damage, BattleTurn turn, ConditionCounters counters) {
		return new ConditionContext(0, 0, event, owner, source, target, damage.move(), null, damage, turn, counters);
	}

	//	Dựng ngữ cảnh điều kiện từ sự kiện đang bắn, cho một chủ effect cụ thể (owner) và bảng số đếm của họ
	public static ConditionContext of(EventContext context, BattleUnit owner, ConditionCounters counters) {
		Move move = context.move() != null ? context.move() : (context.damage() != null ? context.damage().move() : null);
		return new ConditionContext(0, 0, context.event(), owner, context.source(), context.target(), move, context.hit(),
				context.damage(), context.turn(), counters, context.statChanges(), context.moveRank());
	}
}
