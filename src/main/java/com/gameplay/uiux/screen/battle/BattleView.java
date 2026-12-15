package com.gameplay.uiux.screen.battle;

import com.gameplay.battle.engine.entity.battlefield.BattleField;
import com.gameplay.battle.engine.entity.turn.action.target.LineLayout;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.uiux.screen.battle.energy.ether.EtherSpend;
import com.gameplay.uiux.screen.battle.field.BattleBackground;
import com.gameplay.uiux.screen.battle.hp.BossBar;
import com.gameplay.uiux.screen.battle.hp.HpDisplay;
import com.gameplay.uiux.screen.battle.stat.StatStageStrip;
import com.gameplay.uiux.screen.battle.unit.UnitBadge;
import com.gameplay.uiux.screen.battle.unit.UnitPanel;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

public class BattleView {

	private static final int ROW_GAP = 16;							//	Khoảng cách giữa hai ô trong hàng

	/*------------------------------------------------------------------------------------------------------------------
	.	Hit regions																										*/

	private record Hit(Rectangle bounds, BattleUnit unit) {
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final BattleField field;
	private final UnitPanel unitPanel;
	private final BossBar bossBar;
	private final BattleBackground background;					//	Loại sân đấu

	private final HpDisplay hpDisplay = HpDisplay.smooth();
	private final StatStageStrip statStrip = new StatStageStrip();				//	Icon bậc chỉ số dưới panel của unit
	private final Map<BattleUnit, Rectangle> lastBounds = new IdentityHashMap<>();	//	Vị trí gần nhất của từng unit (hiệu ứng vẫn vẽ được khi unit vừa biến mất)

	private static final boolean ENGINE_COLUMNS = true; 								//	false = hàng đều bình thường; true = cột engine (boss ở giữa)
	private final List<BattleUnit> opponentFormation = new ArrayList<>();	//	Thứ tự ô của mỗi phe, chỉ thêm không bớt: unit gục / rời sân vẫn giữ ô, hàng không khép lại
	private final List<BattleUnit> allyFormation = new ArrayList<>();

	private volatile List<Hit> hits = List.of();					//	Vùng bấm của lần vẽ gần nhất
	private volatile Set<BattleUnit> highlighted = Set.of();		//	Unit đang được tô viền (mục tiêu đang nhắm)
	private volatile BattleUnit activeUnit;										//	Unit đang đến lượt (vòng loading dưới chân); null = không có
	private volatile Set<BattleUnit> targetCandidates = Set.of();	//	Mọi unit nhắm được khi đang chọn mục tiêu (vòng aim dưới chân)

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	//	battleTheme: tên theme của sân (vd. stage.getDefaultBattleTheme()); null hoặc không có ảnh thì dùng nền mặc định
	public BattleView(BattleField field, Function<BattleUnit, String> nameOf, String battleTheme) {
		this(field, nameOf, BattleBackground.of(battleTheme));
	}

	public BattleView(BattleField field, Function<BattleUnit, String> nameOf, String battleTheme, EtherSpend etherSpend) {
		this(field, nameOf, BattleBackground.of(battleTheme), etherSpend);
	}

	//	Truyền thẳng loại nền (vd. nền tự vẽ riêng cho trận boss)
	public BattleView(BattleField field, Function<BattleUnit, String> nameOf, BattleBackground background) {
		this(field, nameOf, background, null);
	}

	//	etherSpend: Ether sắp tiêu hao của chiêu đang chọn, để thanh Ether nhấp nháy (null = không xem trước)
	public BattleView(BattleField field, Function<BattleUnit, String> nameOf, BattleBackground background, EtherSpend etherSpend) {
		this.field = field;
		this.unitPanel = new UnitPanel(nameOf, hpDisplay, etherSpend);
		this.bossBar = new BossBar(nameOf, hpDisplay);
		this.background = (background == null) ? new BattleBackground.Gradient() : background;
	}

	//	Bản cũ (chưa chọn sân): nền mặc định
	public BattleView(BattleField field, Function<BattleUnit, String> nameOf) {
		this(field, nameOf, (BattleBackground) null);
	}

	//	Nhận tin khi bậc chỉ số của một unit đổi (để màn hình phát hiệu ứng hào quang lên sprite); null = không nghe
	public void setStatChangeListener(StatStageStrip.StatChangeListener listener) {
		statStrip.setChangeListener(listener);
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Selection																										*/

	//	Tô viền các unit chọn được làm mục tiêu (rỗng = bỏ tô)
	public void setHighlighted(Collection<BattleUnit> units) {
		this.highlighted = (units == null) ? Set.of() : Set.copyOf(units);
	}

	//	Các unit nhắm được khi đang chọn mục tiêu: sprite vẽ vòng aim dưới chân (rỗng = không chọn mục tiêu)
	public void setTargetCandidates(Collection<BattleUnit> units) {
		this.targetCandidates = (units == null) ? Set.of() : Set.copyOf(units);
	}

	//	Unit đang đến lượt hành động: sprite vẽ vòng loading dưới chân (null = bỏ)
	public void setActiveUnit(BattleUnit unit) {
		this.activeUnit = unit;
	}

	public boolean isActiveUnit(BattleUnit unit) {
		return unit != null && unit == activeUnit;
	}

	public boolean isTargetCandidate(BattleUnit unit) {
		return targetCandidates.contains(unit);
	}

	//	Unit này đang là mục tiêu được nhắm (tô viền)
	public boolean isHighlighted(BattleUnit unit) {
		return highlighted.contains(unit);
	}

	//	Unit nằm tại (x, y) của lần vẽ gần nhất (panel hoặc thanh boss); null nếu bấm ra ngoài
	public BattleUnit unitAt(int x, int y) {
		for (Hit hit : hits) {
			if (hit.bounds().contains(x, y)) {
				return hit.unit();
			}
		}
		return null;
	}

	//	Vị trí gần nhất của unit trên màn hình (kể cả unit vừa gục / biến mất); null nếu chưa từng vẽ
	public Rectangle boundsOf(BattleUnit unit) {
		return lastBounds.get(unit);
	}

	//	Còn thanh HP đang chạy dở không (để màn hình biết cần vẽ tiếp)
	public boolean isAnimating() {
		return hpDisplay.isAnimating() || statStrip.isAnimating() || activeUnit != null;				//	Vòng báo lượt xoay liên tục nên cần vẽ tiếp
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public void paint(Graphics2D g, int width, int height) {
		hpDisplay.tick();
		statStrip.tick();
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		background.paint(g, width, height);

		List<Hit> next = new ArrayList<>();

		//	Boss (từ MONARCH): thanh HP riêng lớn ở trên cùng, hàng đối thủ lùi xuống dưới các thanh đó
		int bossBottom = paintBossBars(g, width, next);
		paintRow(g, formationOf(opponentFormation, field.getOpponents()), field.getOpponents(), width, bossBottom + 4, next);			//	Đối thủ: hàng trên
		paintRow(g, formationOf(allyFormation, field.getAllies()), field.getAllies(), width, height - UnitPanel.HEIGHT - 190, next);	//	Bên mình: hàng dưới, chừa chỗ cho menu chiêu

		//	Không còn khung vàng quanh mục tiêu: mục tiêu đang nhắm được thể hiện bằng vòng aim dưới chân (BattleSprites / AimRing)

		for (Hit hit : next) {
			lastBounds.put(hit.unit(), hit.bounds());
		}
		hits = next;
	}

	//	Vẽ thanh HP của các boss còn sống, xếp chồng từ trên xuống; trả về y ngay dưới thanh cuối
	private int paintBossBars(Graphics2D g, int width, List<Hit> out) {
		int w = width - 240;
		int y = 16;
		for (BattleUnit unit : field.getActiveOpponents()) {
			if (UnitBadge.isBoss(unit)) {
				bossBar.paint(g, unit, 120, y, w);
				out.add(new Hit(new Rectangle(120, y, w, BossBar.HEIGHT - 6), unit));
				y += BossBar.HEIGHT;
			}
		}
		return y;
	}

	//	Thêm unit mới vào đội hình (giữ thứ tự cũ, không bao giờ bớt); trả về đội hình đầy đủ gồm cả ô của unit đã rời sân
	private static List<BattleUnit> formationOf(List<BattleUnit> formation, List<BattleUnit> onField) {
		for (BattleUnit unit : onField) {
			if (!formation.contains(unit)) {
				formation.add(unit);
			}
		}
		return List.copyOf(formation);
	}

	//	Xếp đội hình thành một hàng ngang theo ĐÚNG cột của engine (LineLayout, cũng là cột TargetResolver dùng để tính tầm):
	//	cột nhân đôi, hai phe dùng chung trục nên unit nào lệch quá một ô thì cũng nằm xa hơn một ô trên màn hình và đúng là không
	//	với tới. Boss (MONARCH+) luôn ở cột 0. Mỗi unit giữ ô của mình kể cả khi đã gục (hàng không khép lại); unit đã rời sân thì
	//	chỉ chừa ô trống. Boss đã có BossBar nên không vẽ panel nhưng vẫn giữ ô (sprite đứng đúng ô đó và bấm vào ô là chọn được boss)
	private static int[] evenColumns(int count) {								//	Hàng bình thường: đều nhau, canh giữa màn hình (vẫn giữ ô của unit đã gục)
		int[] columns = new int[count];
		for (int i = 0; i < count; i++) {
			columns[i] = 2 * i - (count - 1);
		}
		return columns;
	}

	private void paintRow(Graphics2D g, List<BattleUnit> formation, List<BattleUnit> onField, int width, int y, List<Hit> out) {
		int step = UnitPanel.WIDTH + ROW_GAP;											//	Một ô = một đơn vị cột nhân đôi (2)
		int[] columns = ENGINE_COLUMNS ? LineLayout.columns(formation) : evenColumns(formation.size());	//	Đường lui: bật ENGINE_COLUMNS để quay lại xếp theo cột engine

		for (int i = 0; i < formation.size(); i++) {
			BattleUnit unit = formation.get(i);
			if (!onField.contains(unit)) {
				continue;
			}

			int x = width / 2 + columns[i] * step / 2 - UnitPanel.WIDTH / 2;
			if (!UnitBadge.hasOwnHpBar(unit)) {
				unitPanel.paint(g, unit, x, y);
				statStrip.paint(g, unit, x, y + UnitPanel.HEIGHT);
			}
			out.add(new Hit(new Rectangle(x, y, UnitPanel.WIDTH, UnitPanel.HEIGHT), unit));
		}
	}

	//	Đòn đang bay: giữ thanh HP của unit ở mức trước đòn tới khi chạm (ms); depletesPhase: đòn làm cạn HP phase nên thanh phải tụt hết trước khi đầy lại
	public void holdHp(BattleUnit unit, int damage, long millis, boolean depletesPhase) {
		hpDisplay.hold(unit, damage, millis, depletesPhase);
	}
}