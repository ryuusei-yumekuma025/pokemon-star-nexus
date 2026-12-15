package com.gameplay.battle.engine.event.effect.condition.counter;

//	Đơn vị đo thời gian hồi của effect
public enum CooldownUnit {
	TURNS,												//	Giảm 1 mỗi khi lượt của chủ effect kết thúc
	HITS,												//	Giảm 1 mỗi hit chủ effect đánh trúng (1 hit = 1 lần trúng 1 mục tiêu)
	ROUNDS												//	Giảm 1 mỗi khi hết một vòng của cả trận
}
