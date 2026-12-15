package com.gameplay.battle.engine.event;

import com.gameplay.data.masterdata.attribute.type.PokemonType;
import com.gameplay.data.masterdata.template.move.Move;

//	Một lần mất máu: bao nhiêu, hệ gì, từ nguồn nào. type có thể null nếu sát thương không mang hệ
//	move chỉ có khi source là MOVE_HIT; sát thương phụ thì move là null
public record DamageInfo(int amount, PokemonType type, DamageSource source, Move move) {

	public static DamageInfo ofMoveHit(int amount, PokemonType type, Move move) {
		return new DamageInfo(amount, type, DamageSource.MOVE_HIT, move);
	}

	public static DamageInfo secondary(int amount, PokemonType type, DamageSource source) {
		if (source == DamageSource.MOVE_HIT) {
			throw new IllegalArgumentException("Sát thương phụ không thể có nguồn MOVE_HIT");
		}
		return new DamageInfo(amount, type, source, null);
	}
}
