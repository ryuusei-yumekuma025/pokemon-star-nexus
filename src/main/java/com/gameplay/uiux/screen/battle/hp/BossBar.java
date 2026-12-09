package com.gameplay.uiux.screen.battle.hp;

import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.uiux.core.Screen;
import com.gameplay.uiux.screen.battle.energy.ether.EtherBar;
import com.gameplay.uiux.screen.battle.unit.UnitBadge;
import com.gameplay.uiux.widget.font.ScreenFonts;

import java.awt.*;
import java.util.function.Function;

//	Thanh HP riêng, to, luôn ở trên cùng sân cho kẻ địch từ MONARCH trở lên (unit thường dùng thanh nhỏ ngay tại vị trí của nó,
//	xem UnitPanel). Không có icon. Từ trên xuống: tên + cấp (trái), một thanh HP nổi khối có phần trăm (chữ đậm) đè giữa cạnh dưới,
//	các đoạn phase nhỏ ở đầu bên phải thanh (nếu từ 2 phase), rồi HP / HP
public class BossBar {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int HEIGHT = 116;

	private static final int MAX_BAR_WIDTH = 860;							//	Thanh không kéo dài hết màn hình, nằm giữa
	private static final int BAR_HEIGHT = 14;								//	Bằng thanh HP của unit thường (UnitPanel)
	private static final float PERCENT_SIZE = 12f;						//	Vừa trong thanh cao BAR_HEIGHT
	private static final int ETHER_HEIGHT = 12;
	private static final int ETHER_GAP = 8;
	private static final boolean SHOW_HP_TEXT = false;

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final Function<BattleUnit, String> nameOf;
	private final HpDisplay hpDisplay;
	private final EtherBar etherBar = new EtherBar();

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public BossBar(Function<BattleUnit, String> nameOf, HpDisplay hpDisplay) {
		this.nameOf = nameOf;
		this.hpDisplay = hpDisplay;
	}

	//	Bản cũ: thanh HP không chạy dần
	public BossBar(Function<BattleUnit, String> nameOf) {
		this(nameOf, HpDisplay.instant());
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	//	x, w: vùng ngang dành cho thanh; thanh thật căn giữa vùng đó (rộng tối đa MAX_BAR_WIDTH)
	public void paint(Graphics2D g, BattleUnit unit, int x, int y, int w) {
		int current = unit.getPartnerPokemon().getCurrentHP();
		int max = unit.getPartnerPokemon().getMaxHP();
		float ratio = hpDisplay.ratioOf(unit);
		int percent = (current > 0 && Math.round(ratio * 100) == 0) ? 1 : Math.round(ratio * 100);		//	Còn sống thì không hiện 0%

		int barWidth = Math.min(w, MAX_BAR_WIDTH);
		int barX = x + (w - barWidth) / 2;
		int centerX = barX + barWidth / 2;

		g.setFont(g.getFont().deriveFont(Font.BOLD, 22f));
		OutlinedText.draw(g, nameOf.apply(unit) + "   Lv." + unit.getUnitProfile().getLevel(), barX, y + 22, Color.WHITE);

		int barY = y + 30;
		BevelBar.paint(g, barX, barY, barWidth, BAR_HEIGHT, ratio);
		int bottom = barY + BAR_HEIGHT;

		g.setFont(ScreenFonts.HP_PERCENTAGE.deriveFont(Font.BOLD, 15f));						//	Phần trăm nằm đúng giữa cạnh trên của thanh HP (căn giữa ngang, nửa chữ đè lên đường viền trên)
		FontMetrics fm = g.getFontMetrics();
		int baseline = barY + (fm.getAscent() - fm.getDescent()) / 2;
		OutlinedText.drawCentered(g, percent + "%", centerX, baseline, Color.WHITE);

		if (UnitBadge.showsPhaseBar(unit)) {												//	Các đoạn phase nhỏ nằm trên đầu bên phải thanh
			paintPhases(g, unit, barX + barWidth, barY - 12, ratio);
		}

		etherBar.paint(g, unit, barX, bottom + ETHER_GAP, barWidth, ETHER_HEIGHT, false);	//	Ether dưới thanh HP, cả cụm (chữ + thanh) nằm gọn trong bề ngang thanh HP; boss có thanh nhưng không hiện số

		if (SHOW_HP_TEXT) {														//	Đường lui: bật lại để hiện HP / HP dưới thanh boss
			int below = bottom + 20;
			g.setFont(g.getFont().deriveFont(Font.PLAIN, 16f));
			OutlinedText.drawCentered(g, current + " / " + max, centerX, below + 16, Color.WHITE);
		}
	}

	//	Các phase còn lại xếp từ phải sang trái theo thứ tự sẽ gặp, phase đầu tiên sát mép phải rightEdge: phase hiện tại (chính là
	//	thanh HP: đoạn đầy theo tỉ lệ HP, màu HP), kế đến phase kế tiếp (sáng), rồi các phase xa hơn chưa tới (tối).
	//	Phase đã qua không hiện nữa
	private static void paintPhases(Graphics2D g, BattleUnit unit, int rightEdge, int y, float ratio) {
		int total = unit.getUnitProfile().getStarUnit().getAllPhases().size();
		int current = unit.getCurrentBattlePhase().getPhaseOrdinal();
		int remaining = Math.max(1, total - current + 1);
		int segment = 40;
		int height = 8;
		int gap = 4;

		for (int n = 0; n < remaining; n++) {
			int sx = rightEdge - (n + 1) * segment - n * gap;					//	n = 0 (phase hiện tại / đầu tiên) sát mép phải
			g.setColor(new Color(10, 14, 20, 200));									//	Rãnh tối của mọi đoạn
			g.fillRoundRect(sx, y, segment, height, 4, 4);

			if (n == 0) {
				g.setColor(HpBar.colorOf(ratio));
				g.fillRoundRect(sx, y, Math.max(2, Math.round(segment * Math.max(0f, Math.min(1f, ratio)))), height, 4, 4);
			} else if (n == 1) {
				g.setColor(new Color(255, 190, 70));
				g.fillRoundRect(sx, y, segment, height, 4, 4);
			} else {
				g.setColor(new Color(255, 190, 70, 45));
				g.fillRoundRect(sx, y, segment, height, 4, 4);
			}
		}
	}
}