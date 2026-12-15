package com.gameplay.data.masterdata.data.master.registry.effect;

import com.gameplay.battle.engine.event.effect.Effect;
import com.gameplay.battle.engine.event.effect.EffectLookup;
import com.gameplay.data.masterdata.data.master.registry.Registry;

import java.util.Collection;

public final class EffectRegistry {

	/*------------------------------------------------------------------------------------------------------------------
	1.	Constructor																										*/

	//	Id của effect cũng là code của nó (UPPER_SNAKE_CASE)
	private static final Registry<String, Effect> REGISTRY = new Registry<>("EffectRegistry", "Effect", Effect::id, Effect::id);

	private EffectRegistry() {}

	/*------------------------------------------------------------------------------------------------------------------
	2.	Data Registry Mode																								*/

	public static void freeze() {
		REGISTRY.freeze();
	}

	public static boolean isFrozen() {
		return REGISTRY.isFrozen();
	}

	/*------------------------------------------------------------------------------------------------------------------
	3.	Register																										*/

	public static void register(Effect effect) {
		REGISTRY.register(effect);
	}

	/*------------------------------------------------------------------------------------------------------------------
	4.	Search and Getters																								*/

	public static Effect getById(String effectId) {
		return REGISTRY.getById(effectId);
	}

	public static boolean has(String effectId) {
		try {
			REGISTRY.getById(effectId);
			return true;
		} catch (IllegalArgumentException e) {
			return false;
		}
	}

	public static Collection<Effect> getAllEffects() {
		return REGISTRY.getAll();
	}

	public static int size() {
		return REGISTRY.size();
	}

	//	Cho EffectBinder (engine) tra effect mà không cần biết registry
	public static EffectLookup lookup() {
		return new EffectLookup() {
			@Override
			public boolean has(String id) {
				return EffectRegistry.has(id);
			}

			@Override
			public Effect get(String id) {
				return EffectRegistry.getById(id);
			}
		};
	}

	/*------------------------------------------------------------------------------------------------------------------
	5.	Clear and Reset																									*/

	public static void clear() {
		REGISTRY.clear();
	}

	public static void reset() {
		REGISTRY.reset();
	}
}
