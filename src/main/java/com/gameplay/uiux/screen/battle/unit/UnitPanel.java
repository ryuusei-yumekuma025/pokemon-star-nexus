package com.gameplay.uiux.screen.battle.unit;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.uiux.screen.battle.energy.ether.EtherBar;
import com.gameplay.uiux.screen.battle.energy.ether.EtherSpend;
import com.gameplay.uiux.screen.battle.hp.BevelBar;
import com.gameplay.uiux.screen.battle.hp.HpDisplay;
import com.gameplay.uiux.screen.battle.hp.OutlinedText;

import java.awt.*;
import java.util.function.Function;

//	Thanh HP nhỏ của một unit thường ngay tại vị trí của nó, không icon, không khung: tên + cấp, thanh HP nổi khối có phần trăm
//	đè giữa cạnh dưới, rồi HP / HP. Boss dùng BossBar to ở trên cùng nên ở đây không vẽ gì. Chỉ đọc dữ liệu, không giữ trạng thái trận
public class UnitPanel {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int WIDTH = 210;
	public static final int HEIGHT = 72;

	private static final int BAR_HEIGHT = 14;
	private static final int ETHER_HEIGHT = 12;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final Function<BattleUnit, String> nameOf;			//	Tên hiển thị (dịch ngôn ngữ ở ngoài, panel không biết)
	private final HpDisplay hpDisplay;
	private final EtherBar etherBar;

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	//	etherSpend: Ether sắp tiêu hao của chiêu đang chọn (nhấp nháy trên thanh Ether)
	public UnitPanel(Function<BattleUnit, String> nameOf, HpDisplay hpDisplay, EtherSpend etherSpend) {
		this.nameOf = nameOf;
		this.hpDisplay = hpDisplay;
		this.etherBar = new EtherBar(etherSpend);
	}

	//	Bản cũ: không xem trước Ether tiêu hao
	public UnitPanel(Function<BattleUnit, String> nameOf, HpDisplay hpDisplay) {
		this(nameOf, hpDisplay, null);
	}

	//	Bản cũ: thanh HP không chạy dần
	public UnitPanel(Function<BattleUnit, String> nameOf) {
		this(nameOf, HpDisplay.instant());
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public void paint(Graphics2D g, BattleUnit unit, int x, int y) {
		boolean fainted = unit.isFainted();
		Color text = fainted ? Color.LIGHT_GRAY : Color.WHITE;

		g.setColor(UnitBadge.borderColor(unit));											//	Vạch màu nhỏ cạnh tên để phân biệt phe
		g.fillRoundRect(x, y + 6, 4, 16, 3, 3);
		drawFitted(g, (UnitBadge.isBoss(unit) ? nameOf.apply(unit) + "  " : "") + "Lv." + unit.getUnitProfile().getLevel(), x + 10, y + 19, WIDTH - 10, 15f, text);

		if (fainted || UnitBadge.hasOwnHpBar(unit)) {								//	Gục: bỏ thanh HP, chỉ còn dòng cấp. Boss: HP nằm ở BossBar phía trên sân
			return;
		}

		int current = unit.getPartnerPokemon().getCurrentHP();
		int max = unit.getPartnerPokemon().getMaxHP();
		float ratio = hpDisplay.ratioOf(unit);
		int percent = (current > 0 && Math.round(ratio * 100) == 0) ? 1 : Math.round(ratio * 100);

		int barY = y + 28;
		BevelBar.paint(g, x, barY, WIDTH, BAR_HEIGHT, ratio);
		int bottom = barY + BAR_HEIGHT;

		g.setFont(g.getFont().deriveFont(Font.BOLD, 15f));								//	Phần trăm đè giữa cạnh dưới của thanh
		OutlinedText.drawCentered(g, percent + "%", x + WIDTH / 2, barY + 6, text);

		if (unit.isAlly()) {														//	Đối thủ không hiện số HP, chỉ có thanh và %
			g.setFont(g.getFont().deriveFont(Font.BOLD, 13f));							//	HP / HP cùng hàng với cấp, sát mép phải
			OutlinedText.drawRight(g, current + " / " + max, x + WIDTH, y + 19, text);
		}

		etherBar.paint(g, unit, x, bottom + 5, WIDTH, ETHER_HEIGHT, unit.isAlly());		//	Ether ngay dưới thanh HP; đối thủ có thanh nhưng không hiện số
	}

	//	Tên dài thì thu nhỏ chữ cho vừa chiều rộng (tối thiểu 10pt), vẫn dài hơn thì cắt bớt và thêm "…"
	private static void drawFitted(Graphics2D g, String text, int x, int baseline, int maxWidth, float size, Color color) {
		g.setFont(g.getFont().deriveFont(Font.BOLD, size));
		FontMetrics fm = g.getFontMetrics();
		while (fm.stringWidth(text) > maxWidth && size > 10f) {
			size -= 1f;
			g.setFont(g.getFont().deriveFont(Font.BOLD, size));
			fm = g.getFontMetrics();
		}
		while (fm.stringWidth(text) > maxWidth && text.length() > 1) {
			text = text.substring(0, text.length() - 2) + "…";
			if (fm.stringWidth(text) <= maxWidth) {
				break;
			}
			text = text.substring(0, text.length() - 1);
		}
		OutlinedText.draw(g, text, x, baseline, color);
	}
}