package com.gameplay.battle.engine.event.effect.condition.type;

//	Đo "bị giảm bao nhiêu" theo cách nào. Dùng chung cho điều kiện lúc giảm (StatDrop) và trạng thái hiện tại (LoweredNow)
public enum StatMeasure {
	STAGES,				//	Tổng số bậc bị giảm, cộng mọi chỉ số (ATK -2, DEF -1 -> 3)
	STATS				//	Số chỉ số bị giảm, bất kể mỗi chỉ số giảm mấy bậc (ATK -2, DEF -1 -> 2)
}
