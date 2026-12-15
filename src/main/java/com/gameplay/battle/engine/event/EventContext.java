package com.gameplay.battle.engine.event;

import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.turn.step.MoveHitResult;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.template.move.Move;

import java.util.List;

//	Dữ liệu của MỘT sự kiện, do engine tạo khi bắn. Bất biến; thêm trường bằng các hàm with...
//	subject: unit mà sự kiện xảy ra với, dùng để so với EventScope (BEFORE_DAMAGED: người bị đánh; AFTER_HIT: người đánh; ENTRY: người vào sân)
//	source: kẻ gây ra (người đánh khi subject là người bị đánh); target: mục tiêu của hành động. Trường không có thì null
//	move, moveRank: chiêu đang dùng và bậc thành thạo đang chọn (0 = không có / không rõ); effect riêng của từng bậc dựa vào moveRank
//	statChanges: các lần đổi bậc chỉ số của MỘT hành động (vd. chiêu giảm cả ATK lẫn DEF -> 2 phần tử). Chỉ có ở STAT_CHANGED, còn lại rỗng
public record EventContext(BattleEvent event, BattleUnit subject, BattleUnit source, BattleUnit target, Move move,
						   MoveHitResult hit, DamageInfo damage, BattleTurn turn, List<StatChange> statChanges, int moveRank) {

	//	Hàm tạo cũ (không có moveRank) giữ để code đang gọi không phải sửa
	public EventContext(BattleEvent event, BattleUnit subject, BattleUnit source, BattleUnit target, Move move,
						MoveHitResult hit, DamageInfo damage, BattleTurn turn, List<StatChange> statChanges) {
		this(event, subject, source, target, move, hit, damage, turn, statChanges, 0);
	}

	public EventContext(BattleEvent event, BattleUnit subject, BattleUnit source, BattleUnit target, Move move,
						MoveHitResult hit, DamageInfo damage, BattleTurn turn) {
		this(event, subject, source, target, move, hit, damage, turn, List.of(), 0);
	}

	public static EventContext of(BattleEvent event, BattleUnit subject) {
		return new EventContext(event, subject, null, null, null, null, null, null, List.of(), 0);
	}

	public EventContext withSource(BattleUnit source) {
		return new EventContext(event, subject, source, target, move, hit, damage, turn, statChanges, moveRank);
	}

	public EventContext withTarget(BattleUnit target) {
		return new EventContext(event, subject, source, target, move, hit, damage, turn, statChanges, moveRank);
	}

	public EventContext withMove(Move move) {
		return new EventContext(event, subject, source, target, move, hit, damage, turn, statChanges, moveRank);
	}

	//	Chiêu đang dùng kèm bậc thành thạo đã chọn
	public EventContext withMove(Move move, int moveRank) {
		return new EventContext(event, subject, source, target, move, hit, damage, turn, statChanges, moveRank);
	}

	public EventContext withHit(MoveHitResult hit) {
		return new EventContext(event, subject, source, target, move, hit, damage, turn, statChanges, moveRank);
	}

	public EventContext withDamage(DamageInfo damage) {
		return new EventContext(event, subject, source, target, move, hit, damage, turn, statChanges, moveRank);
	}

	public EventContext withTurn(BattleTurn turn) {
		return new EventContext(event, subject, source, target, move, hit, damage, turn, statChanges, moveRank);
	}

	public EventContext withStatChanges(List<StatChange> statChanges) {
		return new EventContext(event, subject, source, target, move, hit, damage, turn, List.copyOf(statChanges), moveRank);
	}

	public EventContext withStatChange(StatChange statChange) {
		return withStatChanges(List.of(statChange));
	}
}
