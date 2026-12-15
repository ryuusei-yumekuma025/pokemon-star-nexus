package com.gameplay.battle.engine.event;

//	Sát thương đến từ đâu. Chỉ MOVE_HIT mới có chiêu đi kèm; các nguồn còn lại là sát thương phụ
public enum DamageSource {
	MOVE_HIT,											//	Một hit của chiêu
	STATUS_TICK,										//	Sát thương theo lượt do trạng thái (bỏng, độc...)
	FIELD,												//	Sát thương từ sân (hiệu ứng sân, thời tiết)
	EFFECT,												//	Sát thương do một effect gây ra
	RECOIL,												//	Phản sát thương lên người ra đòn
	ITEM												//	Sát thương từ vật phẩm
}
