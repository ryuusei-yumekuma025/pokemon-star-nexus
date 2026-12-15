package com.gameplay.battle.engine.event.effect.source;

import com.gameplay.battle.engine.event.effect.EffectSource;
import com.gameplay.battle.engine.event.effect.EffectSourceGroup;

import java.util.List;
import java.util.Objects;

//	Nguồn chứa nhiều nguồn con: một mode của star partner chứa nhiều talent, mỗi talent có effect riêng.
//	bind(unit, mode) một lần là gắn hết; gỡ mode là gỡ hết. Bản thân nguồn này không có effect riêng
public class CompositeEffectSource implements EffectSource, EffectSourceGroup {
	private final String sourceKey;
	private final List<EffectSource> members;

	public CompositeEffectSource(String sourceKey, List<? extends EffectSource> members) {
		this.sourceKey = Objects.requireNonNull(sourceKey, "sourceKey");
		this.members = List.copyOf(Objects.requireNonNull(members, "members"));
	}

	@Override
	public String effectSourceKey() {
		return sourceKey;
	}

	@Override
	public List<String> effectIds() {
		return List.of();
	}

	@Override
	public List<EffectSource> memberSources() {
		return members;
	}
}
