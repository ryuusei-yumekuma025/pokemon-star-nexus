package com.gameplay.battle.engine.event.effect.condition;

import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.data.masterdata.attribute.type.PokemonType;
import com.gameplay.data.masterdata.template.move.Move;

import java.util.Random;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;
import java.util.function.ToIntFunction;

//	Những cách đọc dữ liệu game mà gói điều kiện cần nhưng không tự biết (BattleUnit, Move, BattleTurn lưu thế nào).
//	Truyền một lần ở chỗ khởi tạo; gói điều kiện nhờ vậy không phụ thuộc cấu trúc các class đó.
//	hpRatioOf       tỉ lệ HP hiện / tối đa (0..1)
//	turnNumberOf    số thứ tự lượt, bắt đầu từ 1
//	moveTypeOf      hệ của chiêu
//	hasType         unit có hệ này không (kể cả hệ phụ của Pokémon hai hệ)
//	isDamaging      chiêu có gây sát thương không (false: chiêu trạng thái / hỗ trợ)
public record GameAccessors(ToDoubleFunction<BattleUnit> hpRatioOf, ToIntFunction<BattleTurn> turnNumberOf,
							Function<Move, PokemonType> moveTypeOf, BiPredicate<BattleUnit, PokemonType> hasType,
							Predicate<Move> isDamaging, Random random) {
}
