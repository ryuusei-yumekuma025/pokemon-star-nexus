package com.gameplay.battle.engine.event;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

//	Effect nghe sự kiện xảy ra với ai, so với chủ effect. Ví dụ FAINT với scope ALLY = "khi đồng đội gục"
public enum EventScope {
	SELF,												//	Chính chủ effect
	ALLY,												//	Đồng đội, không tính chủ effect
	OPPONENT,											//	Phía đối diện
	ANY;												//	Bất kỳ ai

	//	subject: unit mà sự kiện xảy ra với (người bị đánh, người vào sân, người gục...). Không có subject thì chỉ ANY khớp
	public boolean matches(BattleUnit owner, BattleUnit subject, SideResolver sides) {
		if (this == ANY) {
			return true;
		}
		if (owner == null || subject == null) {
			return false;
		}
		return switch (this) {
			case SELF -> owner == subject;
			case ALLY -> owner != subject && sides.sameSide(owner, subject);
			case OPPONENT -> !sides.sameSide(owner, subject);
			case ANY -> true;
		};
	}
}
