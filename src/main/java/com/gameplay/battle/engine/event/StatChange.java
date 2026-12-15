package com.gameplay.battle.engine.event;

//	Một lần chỉ số đổi bậc (stage): chỉ số nào, bậc trước và sau. Dùng với sự kiện STAT_CHANGED
//	stat viết HOA (vd. "ATK", "SPEED") để so sánh không phân biệt cách đặt tên của game
public record StatChange(String stat, int stageBefore, int stageAfter) {

	public StatChange {
		stat = stat == null ? "" : stat.trim().toUpperCase(java.util.Locale.ROOT);
	}

	public int delta() {
		return stageAfter - stageBefore;
	}

	public boolean lowered() {
		return stageAfter < stageBefore;
	}

	public boolean raised() {
		return stageAfter > stageBefore;
	}
}
