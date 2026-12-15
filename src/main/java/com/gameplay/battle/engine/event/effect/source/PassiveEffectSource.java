package com.gameplay.battle.engine.event.effect.source;

import com.gameplay.battle.engine.event.effect.EffectSource;

import java.util.List;
import java.util.Objects;

//	Nguồn effect nội tại, luôn có hiệu lực (không gắn với chiêu nào): talent của star partner, item, trainer, mode...
//	Class game chưa có hoặc chưa muốn implements EffectSource thì tạo một PassiveEffectSource ở chỗ gọi bind là đủ
public class PassiveEffectSource implements EffectSource {
	private final String sourceKey;
	private final List<String> effectIds;

	public PassiveEffectSource(String sourceKey, List<String> effectIds) {
		this.sourceKey = Objects.requireNonNull(sourceKey, "sourceKey");
		this.effectIds = List.copyOf(Objects.requireNonNull(effectIds, "effectIds"));
	}

	//	Tiện lợi: key dạng "<loại>:<id>", vd. of("TALENT", "ROUGH_SKIN", ids)
	public static PassiveEffectSource of(String kind, String id, List<String> effectIds) {
		return new PassiveEffectSource(kind + ":" + id, effectIds);
	}

	@Override
	public String effectSourceKey() {
		return sourceKey;
	}

	@Override
	public List<String> effectIds() {
		return effectIds;
	}
}
