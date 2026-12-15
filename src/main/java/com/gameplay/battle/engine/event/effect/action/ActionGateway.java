package com.gameplay.battle.engine.event.effect.action;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

//	Cổng để action nhờ engine làm những việc phụ thuộc cách game lưu dữ liệu. Engine cài một lần khi tạo EffectManager.
//	Gói effect nhờ vậy không phụ thuộc BattleUnit lưu chỉ số / HP / trạng thái thế nào
public interface ActionGateway {

	//	Đổi bậc một chỉ số (stages âm là giảm). stat viết HOA
	public void changeStat(BattleUnit unit, String stat, int stages);

	//	Hồi máu theo tỉ lệ HP tối đa (0.25 = 25%)
	public void heal(BattleUnit unit, double ratioOfMaxHp);

	//	Gây một trạng thái (tên viết HOA, vd. "BURN")
	public void applyStatus(BattleUnit unit, String status);
}
