package com.gameplay.battle.engine.event;

//	Mọi thời điểm trong trận mà effect có thể lắng nghe. Thêm sự kiện mới chỉ cần thêm một giá trị ở đây
public enum BattleEvent {
	//	Trận
	BATTLE_START, BATTLE_END, PHASE_CHANGE,
	//	Unit
	ENTRY, EXIT, FAINT, REVIVE,
	//	Lượt
	ROUND_BEGIN, ROUND_END, TURN_BEGIN, TURN_END,
	//	Hành động
	BEFORE_MOVE, AFTER_MOVE,
	//	Người đánh
	BEFORE_HIT, AFTER_HIT, MISS, CRIT, KILL,
	//	Người nhận đòn
	BEFORE_DAMAGED, AFTER_DAMAGED, DODGE,
	//	HP
	HP_CROSS_BELOW, HP_CROSS_ABOVE, HP_FULL, HEALED,
	//	Trạng thái
	STATUS_APPLIED, STATUS_REMOVED, STAT_CHANGED,
	//	Star Nexus
	NEXUS_ACTIVATED, NEXUS_ENDED, RESONANCE_UNLOCKED,
	//	Đồng đội, đối thủ
	ALLY_ENTRY, ALLY_FAINT, OPPONENT_FAINT
}
