package com.gameplay.battle.engine.event.effect.action;

import com.gameplay.battle.engine.event.effect.action.type.ChangeStat;
import com.gameplay.battle.engine.event.effect.action.type.Heal;
import com.gameplay.battle.engine.event.effect.action.type.ApplyStatus;
import com.gameplay.battle.engine.event.effect.action.type.ScaleDamage;

import java.util.List;
import java.util.Locale;

//	Các action có sẵn. Args theo thứ tự:
//	REDUCE_DAMAGE [phần giảm 0..1]          vd. ["0.3"] = nhận 70% sát thương (dùng ở BEFORE_HIT / BEFORE_DAMAGED)
//	INCREASE_DAMAGE [phần tăng > 0]         vd. ["0.5"] = gây 150% sát thương
//	CHANGE_STAT [đối tượng, chỉ số, bậc]    vd. ["SOURCE","ATK","-1"]
//	HEAL [đối tượng, tỉ lệ HP tối đa]       vd. ["OWNER","0.25"]
//	APPLY_STATUS [đối tượng, trạng thái]    vd. ["TARGET","BURN"]
//	Đối tượng: OWNER, SUBJECT, SOURCE, TARGET (xem ActionTarget)
public final class StandardActions {

	private StandardActions() {
	}

	public static ActionRegistry create() {
		ActionRegistry registry = new ActionRegistry();
		registry.register("REDUCE_DAMAGE", args -> new ScaleDamage(1.0 - ratioArg(args, 0, "REDUCE_DAMAGE", 0, 1)));
		registry.register("INCREASE_DAMAGE", args -> new ScaleDamage(1.0 + ratioArg(args, 0, "INCREASE_DAMAGE", 0, Double.MAX_VALUE)));
		registry.register("CHANGE_STAT", args -> new ChangeStat(targetArg(args, 0, "CHANGE_STAT"),
				textArg(args, 1, "CHANGE_STAT"), intArg(args, 2, "CHANGE_STAT")));
		registry.register("HEAL", args -> new Heal(targetArg(args, 0, "HEAL"), ratioArg(args, 1, "HEAL", 0, 1)));
		registry.register("APPLY_STATUS", args -> new ApplyStatus(targetArg(args, 0, "APPLY_STATUS"), textArg(args, 1, "APPLY_STATUS")));
		return registry;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Đọc args																										*/

	private static String textArg(List<String> args, int index, String kind) {
		if (args.size() <= index || args.get(index).isBlank()) {
			throw new IllegalArgumentException(kind + " thiếu tham số thứ " + (index + 1));
		}
		return args.get(index).trim();
	}

	private static int intArg(List<String> args, int index, String kind) {
		String text = textArg(args, index, kind);
		try {
			return Integer.parseInt(text);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(kind + " tham số thứ " + (index + 1) + " phải là số nguyên: " + text);
		}
	}

	private static double ratioArg(List<String> args, int index, String kind, double min, double max) {
		String text = textArg(args, index, kind);
		double value;
		try {
			value = Double.parseDouble(text);
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(kind + " tham số thứ " + (index + 1) + " phải là số: " + text);
		}
		if (value < min || value > max || (min == 0 && value == 0 && max == Double.MAX_VALUE)) {
			throw new IllegalArgumentException(kind + " tham số thứ " + (index + 1) + " ngoài khoảng cho phép: " + text);
		}
		return value;
	}

	private static ActionTarget targetArg(List<String> args, int index, String kind) {
		String text = textArg(args, index, kind);
		try {
			return ActionTarget.valueOf(text.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException(kind + " đối tượng không hợp lệ: " + text + " (OWNER, SUBJECT, SOURCE, TARGET)");
		}
	}
}
