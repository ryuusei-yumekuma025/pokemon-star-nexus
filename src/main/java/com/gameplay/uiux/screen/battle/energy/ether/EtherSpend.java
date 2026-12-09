package com.gameplay.uiux.screen.battle.energy.ether;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

//	Lượng Ether sẽ tiêu hao của lượt đang chọn chiêu: màn hình battle ghi vào (unit đang đến lượt + chi phí chiêu đang chọn),
//	EtherBar chỉ đọc để nhấp nháy phần sẽ mất. Không có gì để xem trước thì cost = 0
public class EtherSpend {

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private volatile BattleUnit unit;
	private volatile int cost;

	/*------------------------------------------------------------------------------------------------------------------
	.	Accessors																										*/

	//	unit null hoặc cost <= 0: bỏ xem trước
	public void set(BattleUnit unit, int cost) {
		this.cost = (unit == null) ? 0 : Math.max(0, cost);
		this.unit = unit;
	}

	public void clear() {
		set(null, 0);
	}

	//	Chi phí đang xem trước của unit này (0 nếu không phải unit đang chọn chiêu)
	public int of(BattleUnit target) {
		return (target != null && target == unit) ? cost : 0;
	}
}