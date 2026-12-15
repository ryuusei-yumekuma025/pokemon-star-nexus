package com.gameplay.battle.engine.event.effect.condition;

import com.gameplay.battle.engine.event.effect.condition.counter.ConditionCounters;
import com.gameplay.battle.engine.event.effect.condition.type.Chance;
import com.gameplay.battle.engine.event.effect.condition.type.DamageSourceIs;
import com.gameplay.battle.engine.event.effect.condition.type.DamageTypeIs;
import com.gameplay.battle.engine.event.effect.condition.type.HitLanded;
import com.gameplay.battle.engine.event.effect.condition.type.HitsLanded;
import com.gameplay.battle.engine.event.effect.condition.type.HpRatioAtLeast;
import com.gameplay.battle.engine.event.effect.condition.type.HpRatioBelow;
import com.gameplay.battle.engine.event.effect.condition.type.LevelAtLeast;
import com.gameplay.battle.engine.event.effect.condition.type.MoveIsDamaging;
import com.gameplay.battle.engine.event.effect.condition.type.MoveTypeIs;
import com.gameplay.battle.engine.event.effect.condition.type.MovesUsed;
import com.gameplay.battle.engine.event.effect.condition.type.OffCooldown;
import com.gameplay.battle.engine.event.effect.condition.type.CountRange;
import com.gameplay.battle.engine.event.effect.condition.type.LoweredNow;
import com.gameplay.battle.engine.event.effect.condition.type.StarResonanceRankAtLeast;
import com.gameplay.battle.engine.event.effect.condition.type.StatDrop;
import com.gameplay.battle.engine.event.effect.condition.type.StatMeasure;
import com.gameplay.battle.engine.event.effect.condition.type.TurnMultipleOf;
import com.gameplay.battle.engine.event.effect.condition.type.UnitHasType;
import com.gameplay.battle.engine.event.DamageSource;
import com.gameplay.data.masterdata.attribute.type.PokemonType;

import java.util.List;
import java.util.Locale;

//	Đăng ký sẵn các điều kiện có trong gói này. Những thứ phụ thuộc cách game lưu dữ liệu truyền vào qua GameAccessors.
//	Điều kiện cần kiểu riêng của game (vd. TARGET_HAS_STATUS cần enum trạng thái) thì đăng ký thêm bằng registry.register(...)
public final class StandardConditions {

	private StandardConditions() {
	}

	//	Như create(game), thêm các điều kiện về chỉ số bị giảm
	public static ConditionRegistry create(GameAccessors game, StatAccessors stats) {
		ConditionRegistry registry = create(game);
		//	Khoảnh khắc vừa bị giảm (chỉ đúng ở lần giảm, dùng với STAT_CHANGED)
		//	STAT_LOWERED [chỉ số?]: có chỉ số bị giảm; DROP_STAGES_AT_LEAST [n]: tổng bậc giảm >= n bất kể chỉ số
		//	DROP_STATS_AT_LEAST [k]: >= k chỉ số bị giảm; DROP_STATS_IS [k]: đúng k chỉ số bị giảm, bất kể mấy bậc
		registry.register("STAT_LOWERED", args -> new StatDrop(StatMeasure.STATS, CountRange.atLeast(1), args.isEmpty() ? null : textArg(args, 0, "STAT_LOWERED")));
		registry.register("DROP_STAGES_AT_LEAST", args -> new StatDrop(StatMeasure.STAGES, CountRange.atLeast(intArg(args, 0, "DROP_STAGES_AT_LEAST")), null));
		registry.register("DROP_STATS_AT_LEAST", args -> new StatDrop(StatMeasure.STATS, CountRange.atLeast(intArg(args, 0, "DROP_STATS_AT_LEAST")), null));
		registry.register("DROP_STATS_IS", args -> new StatDrop(StatMeasure.STATS, CountRange.exactly(intArg(args, 0, "DROP_STATS_IS")), null));
		//	Trạng thái hiện tại (đúng ở mọi sự kiện, đã hồi lại thì hết tính)
		//	HAS_LOWERED_STAT: đang có chỉ số nào đó bị giảm; LOWERED_STAGES_AT_LEAST [n]: tổng bậc đang giảm >= n
		//	LOWERED_STATS_AT_LEAST [k]: đang >= k chỉ số bị giảm; LOWERED_STATS_IS [k]: đúng k chỉ số
		registry.register("HAS_LOWERED_STAT", args -> new LoweredNow(StatMeasure.STATS, CountRange.atLeast(1), stats.loweredStageTotal(), stats.loweredStatCount()));
		registry.register("LOWERED_STAGES_AT_LEAST", args -> new LoweredNow(StatMeasure.STAGES, CountRange.atLeast(intArg(args, 0, "LOWERED_STAGES_AT_LEAST")), stats.loweredStageTotal(), stats.loweredStatCount()));
		registry.register("LOWERED_STATS_AT_LEAST", args -> new LoweredNow(StatMeasure.STATS, CountRange.atLeast(intArg(args, 0, "LOWERED_STATS_AT_LEAST")), stats.loweredStageTotal(), stats.loweredStatCount()));
		registry.register("LOWERED_STATS_IS", args -> new LoweredNow(StatMeasure.STATS, CountRange.exactly(intArg(args, 0, "LOWERED_STATS_IS")), stats.loweredStageTotal(), stats.loweredStatCount()));
		return registry;
	}

	public static ConditionRegistry create(GameAccessors game) {
		ConditionRegistry registry = new ConditionRegistry();
		registry.register("STAR_RESONANCE_RANK_AT_LEAST", args -> new StarResonanceRankAtLeast(intArg(args, 0, "STAR_RESONANCE_RANK_AT_LEAST")));
		registry.register("LEVEL_AT_LEAST", args -> new LevelAtLeast(intArg(args, 0, "LEVEL_AT_LEAST")));
		registry.register("HP_FULL", args -> HpRatioAtLeast.fullHp(game.hpRatioOf()));
		registry.register("HP_RATIO_AT_LEAST", args -> new HpRatioAtLeast(ratioArg(args, 0, "HP_RATIO_AT_LEAST"), game.hpRatioOf()));
		registry.register("HP_RATIO_BELOW", args -> new HpRatioBelow(ratioArg(args, 0, "HP_RATIO_BELOW"), game.hpRatioOf()));
		registry.register("HITS_LANDED", args -> new HitsLanded(intArg(args, 0, "HITS_LANDED")));
		registry.register("HIT_LANDED", args -> new HitLanded());
		registry.register("CHANCE", args -> new Chance(ratioArg(args, 0, "CHANCE"), game.random()));
		registry.register("TURN_MULTIPLE_OF", args -> new TurnMultipleOf(intArg(args, 0, "TURN_MULTIPLE_OF"), game.turnNumberOf()));
		registry.register("OFF_COOLDOWN", args -> new OffCooldown(textArg(args, 0, "OFF_COOLDOWN")));

		//	Theo hệ và theo loại chiêu / nguồn sát thương
		registry.register("MOVE_TYPE_IS", args -> new MoveTypeIs(typeArg(args, 0, "MOVE_TYPE_IS"), game.moveTypeOf()));
		registry.register("MOVE_IS_DAMAGING", args -> new MoveIsDamaging(game.isDamaging()));
		registry.register("DAMAGE_TYPE_IS", args -> new DamageTypeIs(typeArg(args, 0, "DAMAGE_TYPE_IS")));
		registry.register("DAMAGE_SOURCE_IS", args -> new DamageSourceIs(enumArg(DamageSource.class, args, 0, "DAMAGE_SOURCE_IS")));
		registry.register("OWNER_HAS_TYPE", args -> new UnitHasType(UnitHasType.Role.OWNER, typeArg(args, 0, "OWNER_HAS_TYPE"), game.hasType()));
		registry.register("SOURCE_HAS_TYPE", args -> new UnitHasType(UnitHasType.Role.SOURCE, typeArg(args, 0, "SOURCE_HAS_TYPE"), game.hasType()));
		registry.register("TARGET_HAS_TYPE", args -> new UnitHasType(UnitHasType.Role.TARGET, typeArg(args, 0, "TARGET_HAS_TYPE"), game.hasType()));

		//	MOVES_USED: args = [số lần] hoặc [số lần, hệ]; không có hệ là đếm mọi hệ
		registry.register("MOVES_USED", args -> {
			int required = intArg(args, 0, "MOVES_USED");
			String qualifier = args.size() > 1 ? typeArg(args, 1, "MOVES_USED").name() : ConditionCounters.TOTAL;
			return new MovesUsed(required, qualifier);
		});
		return registry;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Argument helpers																								*/

	private static String textArg(List<String> args, int index, String kind) {
		if (args == null || args.size() <= index || args.get(index).isBlank()) {
			throw new IllegalArgumentException(kind + " thiếu tham số thứ " + (index + 1));
		}
		return args.get(index).trim();
	}

	private static int intArg(List<String> args, int index, String kind) {
		String text = textArg(args, index, kind);
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(kind + " cần số nguyên, nhận được: " + text);
		}
	}

	private static double ratioArg(List<String> args, int index, String kind) {
		String text = textArg(args, index, kind);
		double value;
		try {
			value = Double.parseDouble(text);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(kind + " cần số thực, nhận được: " + text);
		}
		if (value < 0 || value > 1) {
			throw new IllegalArgumentException(kind + " cần giá trị từ 0 đến 1, nhận được: " + text);
		}
		return value;
	}

	private static PokemonType typeArg(List<String> args, int index, String kind) {
		return enumArg(PokemonType.class, args, index, kind);
	}

	private static <E extends Enum<E>> E enumArg(Class<E> type, List<String> args, int index, String kind) {
		String text = textArg(args, index, kind);
		try {
			return Enum.valueOf(type, text.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException(kind + " không có giá trị: " + text);
		}
	}
}
