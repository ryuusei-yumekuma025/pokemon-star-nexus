package com.gameplay.uiux.screen.battle.sprite.effect;

import com.gameplay.data.masterdata.template.move.Move;

//	Chiêu nào có hiệu ứng gì. Đổi nguồn dữ liệu (JSON của chiêu, bảng trong code) thì chỉ thay lớp cài đặt
public interface MoveEffectResolver {

	//	null = chiêu không có hiệu ứng riêng
	MoveEffect effectOf(Move move);
}