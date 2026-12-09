package com.gameplay.uiux.screen.battle.sprite.effect;

import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.combat.resonance.ResonanceMove;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;

//	Id chiêu dùng làm khoá tra bảng hiệu ứng / anim. Pokémon move có id dạng pm_%06d (số chiêu); resonance move và Star Nexus move thì lấy theo
//	move gốc (prototype), nên chung một prototype sẽ chung hiệu ứng. Khoá được chuẩn hoá (chữ thường, bỏ ký tự đặc biệt)
public final class MoveIds {

	private static final java.util.regex.Pattern PM_NUMBER = java.util.regex.Pattern.compile("pm(\\d+)");

	private MoveIds() {
	}

	//	Id của Pokémon move theo số chiêu trong game chính, vd. pokemonMove(284) = "pm_000284" (Eruption)
	public static String pokemonMove(int moveNumber) {
		return String.format("pm_%06d", moveNumber);
	}

	//	Khoá tra bảng của một chiêu: resonance move (id dạng RM_...) và Star Nexus move đổi sang move gốc (prototype), Pokémon move dùng id của chính nó
	public static String of(Move move) {
		Move source = move;
		if (move instanceof ResonanceMove resonance && resonance.getMovePrototype() != null) {
			source = resonance.getMovePrototype();
		} else if (move instanceof StarNexusMove nexus && nexus.getMovePrototype() != null) {
			source = nexus.getMovePrototype();
		}
		return normalize(source.getMoveId());
	}

	public static String normalize(Object id) {
		String key = String.valueOf(id).toLowerCase().replaceAll("[^a-z0-9]", "");
		java.util.regex.Matcher number = PM_NUMBER.matcher(key);
		return number.matches() ? "pm" + Long.parseLong(number.group(1)) : key;			//	pm_000085 / PM_00000085 đều về "pm85": độ rộng phần số không ảnh hưởng
	}
}