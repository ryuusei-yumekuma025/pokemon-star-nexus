package com.gameplay.battle.engine.event.effect;

import com.gameplay.battle.engine.entity.unit.BattleUnit;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

//	Gắn / gỡ effect của một EffectSource lên unit. Engine gọi khi: vào trận (bind mọi nguồn của unit), đổi mode hoặc phase
//	(rebind talent cũ -> mới), đổi item, unit gục (unbindAll). Nguồn chỉ cần đưa id; binder tra EffectLibrary và gắn qua EffectManager.
//	Nguồn là EffectSourceGroup (vd. chiêu có effect theo bậc) thì các nguồn con được gắn / gỡ cùng
public class EffectBinder {

	private final EffectLookup library;
	private final EffectManager manager;

	public EffectBinder(EffectLookup library, EffectManager manager) {
		this.library = Objects.requireNonNull(library, "library");
		this.manager = Objects.requireNonNull(manager, "manager");
	}

	//	Gắn mọi effect của nguồn (và nguồn con). Id không có trong kho thì ném lỗi TRƯỚC khi gắn cái nào (không gắn dở)
	public List<ActiveEffect> bind(BattleUnit owner, EffectSource source) {
		List<EffectSource> sources = expand(source);
		for (EffectSource each : sources) {
			resolve(each);
		}
		List<ActiveEffect> result = new ArrayList<>();
		for (EffectSource each : sources) {
			for (Effect effect : resolve(each)) {
				Effect scoped = effect.withCondition(effect.condition().and(context -> each.appliesTo(context.move(), context.moveRank())));
				result.add(manager.attach(scoped, owner, each.effectSourceKey()));
			}
		}
		return result;
	}

	public void unbind(BattleUnit owner, EffectSource source) {
		for (EffectSource each : expand(source)) {
			manager.detachSource(owner, each.effectSourceKey());
		}
	}

	//	Đổi nguồn (vd. mode cũ -> mode mới). Nguồn mới lỗi thì nguồn cũ vẫn còn nguyên
	public List<ActiveEffect> rebind(BattleUnit owner, EffectSource oldSource, EffectSource newSource) {
		for (EffectSource each : expand(newSource)) {
			resolve(each);
		}
		unbind(owner, oldSource);
		return bind(owner, newSource);
	}

	public void bindAll(BattleUnit owner, Collection<? extends EffectSource> sources) {
		for (EffectSource source : sources) {
			for (EffectSource each : expand(source)) {
				resolve(each);
			}
		}
		for (EffectSource source : sources) {
			bind(owner, source);
		}
	}

	public void unbindAll(BattleUnit owner) {
		manager.detachAll(owner);
	}

	//	Kiểm tra lúc nạp dữ liệu: trả id mà nguồn (và nguồn con) ghi nhưng kho chưa có (rỗng là ổn).
	//	Gọi sau khi nạp xong cả effect lẫn move/talent
	public List<String> missingIds(EffectSource source) {
		List<String> missing = new ArrayList<>();
		for (EffectSource each : expand(source)) {
			for (String id : each.effectIds()) {
				if (!library.has(id) && !missing.contains(id)) {
					missing.add(id);
				}
			}
		}
		return missing;
	}

	private List<EffectSource> expand(EffectSource source) {
		List<EffectSource> result = new ArrayList<>();
		result.add(source);
		if (source instanceof EffectSourceGroup group) {
			result.addAll(group.memberSources());
		}
		return result;
	}

	private List<Effect> resolve(EffectSource source) {
		List<String> missing = new ArrayList<>();
		for (String id : source.effectIds()) {
			if (!library.has(id)) {
				missing.add(id);
			}
		}
		if (!missing.isEmpty()) {
			throw new IllegalArgumentException(source.effectSourceKey() + " ghi effect không tồn tại: " + missing);
		}
		List<Effect> effects = new ArrayList<>();
		for (String id : source.effectIds()) {
			effects.add(library.get(id));
		}
		return effects;
	}
}
