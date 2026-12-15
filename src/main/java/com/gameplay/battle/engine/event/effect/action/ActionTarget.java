package com.gameplay.battle.engine.event.effect.action;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.event.EventContext;

//	Action tác động lên ai. Tên trùng các vai trong EventContext
public enum ActionTarget {
	OWNER,				//	Chủ effect
	SUBJECT,			//	Unit mà sự kiện xảy ra với (người bị đánh, người vào sân...)
	SOURCE,				//	Kẻ gây ra
	TARGET;				//	Mục tiêu của hành động

	//	Null nếu sự kiện không có vai đó: action bỏ qua
	public BattleUnit resolve(EventContext context, BattleUnit owner) {
		return switch (this) {
			case OWNER -> owner;
			case SUBJECT -> context.subject();
			case SOURCE -> context.source();
			case TARGET -> context.target();
		};
	}
}
