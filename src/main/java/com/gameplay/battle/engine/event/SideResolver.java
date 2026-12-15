package com.gameplay.battle.engine.event;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

//	Cho biết hai unit có cùng phe không. Truyền từ engine vào để gói event không phụ thuộc cách game chia phe
@FunctionalInterface
public interface SideResolver {

	public boolean sameSide(BattleUnit a, BattleUnit b);
}
