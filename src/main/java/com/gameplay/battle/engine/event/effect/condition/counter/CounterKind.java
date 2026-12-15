package com.gameplay.battle.engine.event.effect.condition.counter;

//	Loại số đếm theo từng unit; thêm loại mới chỉ cần thêm giá trị ở đây
//	Mỗi loại có thể đếm thêm theo một nhãn phụ (vd. MOVES_USED theo hệ chiêu), xem ConditionCounters.TOTAL
public enum CounterKind {
	HITS_LANDED,										//	Số hit đã trúng (1 hit = 1 lần trúng 1 mục tiêu) kể từ lần reset gần nhất
	MOVES_USED											//	Số lần dùng chiêu (trúng hay trượt, bao nhiêu mục tiêu cũng chỉ là 1 lần); nhãn phụ là hệ của chiêu
}
