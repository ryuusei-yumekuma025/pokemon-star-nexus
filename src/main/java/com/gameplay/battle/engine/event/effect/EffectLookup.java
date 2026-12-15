package com.gameplay.battle.engine.event.effect;

//	Nơi tra effect theo id. EffectBinder chỉ cần biết thế này, nên kho thật (EffectRegistry) hay kho trong bộ nhớ (EffectLibrary) đều dùng được
public interface EffectLookup {

	public boolean has(String id);

	//	Ném IllegalArgumentException nếu không có
	public Effect get(String id);
}
