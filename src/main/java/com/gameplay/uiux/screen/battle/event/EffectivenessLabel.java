package com.gameplay.uiux.screen.battle.event;

import com.gameplay.data.masterdata.attribute.type.TypeEffectiveness;
import com.utils.StringUtils;

import java.awt.Color;
import java.util.function.Function;

//	Chữ "Super Effective" / "Not Very Effective"... nổi trên mục tiêu: lấy theo i18n với khoá type.effectiveness.<tên hiệu quả viết thường snake_case>
//	(vd. SUPER_EFFECTIVE -> type.effectiveness.super_effective). Hiệu quả bình thường (và khoá chưa có bản dịch) thì không hiện gì
@FunctionalInterface
public interface EffectivenessLabel {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	String KEY_PREFIX = "type.effectiveness.";

	/*------------------------------------------------------------------------------------------------------------------
	.	Contract																										*/

	//	Chữ cần hiện, null = không hiện
	String labelOf(TypeEffectiveness effectiveness);

	/*------------------------------------------------------------------------------------------------------------------
	.	Factory																											*/

	//	i18n: hàm tra khoá -> bản dịch (trả null / rỗng / chính khoá nếu chưa có thì coi như không có chữ)
	static EffectivenessLabel ofI18n(Function<String, String> i18n) {
		return effectiveness -> {
			if (effectiveness == null || effectiveness == TypeEffectiveness.NEUTRAL_EFFECTIVE || i18n == null) {
				return null;
			}

			String key = KEY_PREFIX + StringUtils.lowerSnakeCase(effectiveness.name());
			String text = i18n.apply(key);
			return (StringUtils.isNullOrBlank(text) || text.equals(key)) ? null : text;
		};
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Style																											*/

	static Color colorOf(TypeEffectiveness effectiveness) {
		return switch (effectiveness) {
			case EXTREMELY_EFFECTIVE -> new Color(255, 90, 60);
			case SUPER_EFFECTIVE -> new Color(255, 170, 60);
			case NOT_VERY_EFFECTIVE -> new Color(150, 175, 215);
			case MOSTLY_INEFFECTIVE, NO_EFFECT -> new Color(125, 135, 175);
			default -> new Color(230, 230, 240);
		};
	}
}