package com.gameplay.battle.engine.event.effect;

import java.util.List;

//	Nguồn effect có kèm các nguồn con, vd. chiêu có effect riêng cho từng bậc thành thạo. EffectBinder gắn / gỡ nguồn con cùng lúc với nguồn chính,
//	nên engine chỉ gọi bind(unit, move) một lần
public interface EffectSourceGroup {

	//	Các nguồn con, mỗi nguồn có effectSourceKey riêng và duy nhất
	public List<EffectSource> memberSources();
}
