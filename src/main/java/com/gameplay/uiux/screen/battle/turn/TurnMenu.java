package com.gameplay.uiux.screen.battle.turn;

import com.gameplay.battle.engine.entity.turn.BattleTurn;
import com.gameplay.battle.engine.entity.unit.BattleTrainer;
import com.gameplay.battle.engine.entity.unit.BattleUnit;
import com.gameplay.battle.engine.entity.unit.starnexus.StardustTuning;
import com.gameplay.data.masterdata.template.move.Move;
import com.gameplay.data.masterdata.template.move.combat.CombatMove;
import com.gameplay.data.masterdata.template.move.combat.resonance.ResonanceMove;
import com.gameplay.data.masterdata.template.move.starnexus.StarNexusMove;
import com.gameplay.data.masterdata.template.move.tactic.TacticMove;
import com.gameplay.uiux.screen.battle.hp.OutlinedText;
import com.gameplay.uiux.screen.battle.move.BorderShimmer;
import com.gameplay.uiux.screen.battle.move.HexCluster;
import com.gameplay.uiux.screen.battle.move.HexIcon;
import com.gameplay.uiux.screen.battle.move.MoveNameResolver;
import com.gameplay.uiux.screen.battle.move.MoveTypeStyle;
import com.gameplay.uiux.widget.font.ScreenFonts;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.ObjIntConsumer;

//	Menu lượt của người chơi: tên unit, các nút chiêu (mờ nếu không dùng được) và nút Kết thúc lượt và nút Bỏ chạy
public class TurnMenu {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int HEIGHT = 170;

	private static final int CELL_RADIUS = 58;							//	Bán kính ô lục giác
	private static final int CELL_GAP = 22;								//	Khe giữa các ô
	private static final int MARGIN_RIGHT = 20;
	private static final int MARGIN_BOTTOM = 16;
	private static final int TACTIC_MAX = 4;									//	Số chiêu Tactic tối đa
	private static final double ACTION_SCALE = 0.6;							//	Ô chức năng (Kết thúc lượt / Bỏ chạy) là lục giác nhỏ đặt ở hai góc trống của cụm
	private static final int COMBAT_INDEX = 1;									//	Chỉ số nút ở menu gốc: Tactic (0, dưới trái), Combat (1, trên trái), End (2, phải)
	private static final int NEXUS_INDEX = 3;									//	Star Nexus (ultimate): ô thứ 4 của menu gốc, nằm trên ô End, chỉ hiện khi unit có Star Nexus move
	private static final double COS30 = Math.sqrt(3) / 2;
	private static final double[][] FAN_NEXUS = {{-COS30, -0.5}, {0, -1}, {-COS30, -1.5}};	//	Ba chế độ nổi lên phía trên bên trái: Nova, Asterism, Constellation
	private static final String NEXUS_ICON = "ui/battle/icon/nexus.png";
	private static final String[] ROOT_NAMES = {"Tactic", "Combat", "Kết thúc lượt", "Star Nexus"};
	private static final int ROOT_COUNT = 3;									//	Menu gốc: tam giác liền khối ở dưới cùng bên phải - cột trái Combat (trên) / Tactic (dưới), End ở bên phải
	private static final long POP_NANOS = 320_000_000L;							//	Thời gian các ô chiêu "nổi" ra khỏi nút Quay lại
	private static final long POP_STAGGER_NANOS = 45_000_000L;					//	Mỗi ô nổi trễ hơn ô trước chừng này
	private static final float EDGE_DARKNESS = 0.42f;							//	Viền = màu nút nhân hệ số này (cùng tông, đậm hơn)
	private static final float TYPE_ICON_SCALE = 1.0f;						//	Ảnh hệ phóng to bao nhiêu lần so với bề ngang ô (hình trắng nằm giữa ảnh nên phần phóng ra chỉ là màu nền)
	private static final float EDGE_WIDTH = 4f;									//	Độ dày viền hex
	private static final float ICON_DARKNESS = 0.32f;							//	Icon = màu nút nhân hệ số này (nhỏ hơn = đậm hơn)
	private static final int ICON_THICKNESS = 5;								//	Làm dày nét icon thêm bấy nhiêu px (trên ảnh gốc 480 px)
	private static final int ICON_SIZE = 64;									//	Icon trong ô menu gốc
	private static final String TACTIC_ICON = "ui/battle/icon/tactic.png";		//	Icon Tactic (thiếu ảnh thì ô hiện chữ)
	private static final String END_ICON = "ui/battle/icon/end.png";			//	Icon Kết thúc lượt (thiếu ảnh thì ô hiện chữ)
	private static final String COMBAT_ICON = "ui/battle/icon/combat.png";		//	resources/assets/<đường dẫn>; thiếu ảnh thì ô chỉ hiện chữ

	private static final char BULLET = '\u2022';								//	Dấu nối tên chiêu / tên rank (hiển thị ở dòng riêng)
	private static final char STAR = '\u272A';									//	✪ (bản cũ của dấu nối)
	private static final String[] NAME_SEPARATORS = {" - ", " – ", " — ", " · ", ": ", " / "};	//	Dấu nối tên chiêu: tách xuống dòng riêng

	private static final Color CELL_TOP = new Color(116, 168, 250);
	private static final Color CELL_BOTTOM = new Color(64, 112, 206);
	private static final Color DEFAULT_OUTLINE = new Color(8, 18, 50, 235);	//	Viền chữ mặc định
	private static final Color CELL_EDGE = new Color(10, 24, 60);
	private static final Color COMBAT_TOP = new Color(228, 78, 78);			//	Màu "chiến đấu": đỏ thẫm, để icon đỏ cam nổi lên
	private static final Color COMBAT_BOTTOM = new Color(164, 40, 52);
	private static final Color NEXUS_TOP = new Color(150, 96, 232);
	private static final Color NEXUS_BOTTOM = new Color(86, 52, 170);
	private static final Color END_TOP = new Color(252, 204, 84);
	private static final Color END_BOTTOM = new Color(214, 134, 36);
	private static final Color BACK_TOP = new Color(96, 110, 134);				//	Ô giữa "Quay lại": xám xanh, luôn hiện
	private static final Color BACK_BOTTOM = new Color(52, 62, 84);
	private static final Color FLEE_TOP = new Color(170, 84, 90);
	private static final Color FLEE_BOTTOM = new Color(96, 40, 52);

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final Function<BattleUnit, String> unitName;
	private final MoveNameResolver moveName;								//	Tên chiêu theo rank (i18n)
	private final Runnable onEndTurn;
	private final Runnable onFlee;										//	null = không có nút Bỏ chạy
	private final java.util.function.Consumer<Move> onMovePicked;			//	Bước sau: chọn mục tiêu rồi ra đòn

	private final HexCluster cluster = new HexCluster(CELL_RADIUS, CELL_GAP);

	private enum Mode {
		ROOT, COMBAT, TACTIC, RANK, NEXUS												//	RANK: menu chọn rank của một chiêu Combat (mỗi ô một rank, hiện tên theo rank)
	}

	private final HexIcon[] rootIcons = {new HexIcon(TACTIC_ICON), new HexIcon(COMBAT_ICON), new HexIcon(END_ICON), new HexIcon(NEXUS_ICON)};	//	Icon của Tactic / Combat / End (null = không icon)
	private Mode mode = Mode.ROOT;											//	ROOT: ba nút Combat / Tactic / End; COMBAT, TACTIC: cụm chiêu của nhóm đó
	private final Runnable backAction = this::back;							//	Giữ một đối tượng cố định để nhận ra ô "Quay lại" đang rê chuột
	private volatile long closingAt = 0;										//	Lúc bắt đầu thu các ô chiêu về nút gốc (0 = không đang thu)
	private volatile long openedAt = System.nanoTime();						//	Lúc mở nhóm chiêu (cho hiệu ứng nổi ra)
	private List<Runnable> rootActions = List.of();							//	Hành động của từng nút ở menu gốc (null = nút mờ, không bấm được)
	private int focus = 0;												//	Ô chiêu đang được chọn bằng bàn phím
	private List<Move> shownMoves = List.of();
	private List<Move> lastCombat = List.of();								//	Danh sách chiêu Combat của lần vẽ gần nhất
	private List<Point> moveCenters = List.of();							//	Tâm từng ô chiêu ở lần vẽ gần nhất (để chia vùng + / chọn / -)
	private CombatMove rankMove;											//	Chiêu đang chọn rank (mode RANK)
	private int[] rankNumbers = {};										//	Số rank của từng ô trong menu rank (1-based)
	private boolean[] rankUsable = {};									//	Rank nào dùng được (đủ ether...) tại lúc mở menu rank
	private List<Polygon> moveShapes = List.of();						//	Hình lục giác của từng ô chiêu ở lần vẽ gần nhất (để rê chuột)
	private volatile BattleTurn shownTurn;

	private Function<BattleUnit, StarNexusMove> nexusMoveOf = unit -> null;			//	Star Nexus move của unit (null = không có, ô Nexus không hiện)
	private Function<BattleUnit, StardustTuning> stardustTuningOf = unit -> null;			//	Thanh nạp stardust / nova của unit
	private ObjIntConsumer<StarNexusMove> onNexusPicked;							//	Bước sau: chọn mục tiêu rồi ra đòn ở phase đã chọn (1 Nova, 2 Asterism, 3 Constellation)
	private StarNexusMove nexusMove;												//	Star Nexus move / thanh nạp của unit đang đến lượt (lần vẽ gần nhất)
	private StardustTuning stardustTuning;

	private record ActionHit(Polygon shape, Runnable action) {
	}

	private volatile Runnable hotAction;										//	Ô chức năng đang được rê chuột lên (chỉ lúc này mới hiện nền)
	private List<ActionHit> actionHits = List.of();						//	Ô chức năng của lần vẽ gần nhất

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public TurnMenu(Function<BattleUnit, String> unitName, MoveNameResolver moveName,
					java.util.function.Consumer<Move> onMovePicked, Runnable onEndTurn, Runnable onFlee) {
		this.unitName = unitName;
		this.moveName = moveName;
		this.onMovePicked = onMovePicked;
		this.onEndTurn = onEndTurn;
		this.onFlee = onFlee;
	}

	//	Bản cũ: tên chiêu không phụ thuộc rank
	public TurnMenu(Function<BattleUnit, String> unitName, Function<Move, String> moveName,
					java.util.function.Consumer<Move> onMovePicked, Runnable onEndTurn, Runnable onFlee) {
		this(unitName, MoveNameResolver.ofMove(moveName), onMovePicked, onEndTurn, onFlee);
	}

	//	Bản cũ (không có nút Bỏ chạy)
	public TurnMenu(Function<BattleUnit, String> unitName, Function<Move, String> moveName,
					java.util.function.Consumer<Move> onMovePicked, Runnable onEndTurn) {
		this(unitName, MoveNameResolver.ofMove(moveName), onMovePicked, onEndTurn, null);
	}

	//	Gắn Star Nexus (ultimate) vào menu; không gọi thì menu như cũ
	public void setNexus(Function<BattleUnit, StarNexusMove> moveOf, Function<BattleUnit, StardustTuning> chargeOf,
						 ObjIntConsumer<StarNexusMove> onPicked) {
		this.nexusMoveOf = moveOf;
		this.stardustTuningOf = chargeOf;
		this.onNexusPicked = onPicked;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Rendering																										*/

	public void paint(Graphics2D g, BattleTurn turn, int width, int height) {
		BattleUnit actor = turn.getBattleUnit();
		int top = height - HEIGHT;

		if (shownTurn != turn) {													//	Lượt mới: về lại menu gốc
			mode = Mode.ROOT;
			closingAt = 0;
			rankMove = null;
			focus = COMBAT_INDEX;													//	Mỗi lượt con trỏ bắt đầu ở Combat
		}
		shownTurn = turn;

		//	Không còn ghi "Lượt của ...": unit đến lượt được báo bằng vòng loading dưới chân (BattleSprites / TurnRing)

		List<Move> combat = new ArrayList<>();
		List<Move> tactic = new ArrayList<>();
		for (Move move : actor.getMoveset()) {
			(move instanceof TacticMove ? tactic : combat).add(move);
		}
		combat = capped(combat, HexCluster.MAX);
		tactic = capped(tactic, TACTIC_MAX);
		lastCombat = combat;
		nexusMove = nexusMoveOf.apply(actor);
		stardustTuning = (nexusMove == null) ? null : stardustTuningOf.apply(actor);
		if (stardustTuning == null) {
			nexusMove = null;
		}
		if (mode == Mode.COMBAT && combat.isEmpty() || mode == Mode.TACTIC && tactic.isEmpty() || mode == Mode.RANK && rankMove == null || mode == Mode.NEXUS && nexusMove == null) {
			mode = Mode.ROOT;
		}

		if (closingAt != 0 && mode != Mode.ROOT) {									//	Thu xong (ô cuối đã chui hẳn vào nút) thì mới về menu gốc
			int count = (mode == Mode.NEXUS) ? StardustTuning.PHASES : (mode == Mode.RANK) ? rankNumbers.length : (mode == Mode.COMBAT ? combat : tactic).size();
			if (System.nanoTime() - closingAt > POP_NANOS + Math.max(0, count - 1) * POP_STAGGER_NANOS) {
				finishClose();
			}
		}

		int right = width - MARGIN_RIGHT;
		int bottom = height - MARGIN_BOTTOM;
		Object oldAa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		if (mode == Mode.ROOT) {
			shownMoves = List.of();
			focus = Math.max(0, Math.min(focus, rootCount() - 1));
			paintRoot(g, combat, tactic, right, bottom);
		} else {
			shownMoves = (mode == Mode.NEXUS) ? Collections.nCopies(StardustTuning.PHASES, nexusMove)
					: (mode == Mode.RANK) ? Collections.nCopies(rankNumbers.length, rankMove) : (mode == Mode.COMBAT ? combat : tactic);
			focus = Math.max(0, Math.min(focus, shownMoves.size() - 1));
			paintMoves(g, turn, right, bottom);
		}
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : oldAa);
	}

	private int rootCount() {															//	3 nút, thêm Star Nexus nếu unit có
		return nexusMove == null ? ROOT_COUNT : ROOT_COUNT + 1;
	}

	//	Tâm các nút gốc: tam giác 3 ô + ô Star Nexus nằm ngay trên ô End
	private Point[] rootCenters(int right, int bottom) {
		Point[] triangle = cluster.triangleCenters(right, bottom);
		Point nexus = new Point(triangle[2].x, (int) Math.round(triangle[2].y - cluster.spacing()));
		return new Point[]{triangle[0], triangle[1], triangle[2], nexus};
	}

	private static List<Move> capped(List<Move> moves, int max) {					//	Combat tối đa 6 chiêu, Tactic tối đa 4
		return moves.size() > max ? moves.subList(0, max) : moves;
	}

	//	Menu gốc: ba lục giác lớn Combat / Tactic / End (nhóm không có chiêu thì mờ và không bấm được)
	private void paintRoot(Graphics2D g, List<Move> combat, List<Move> tactic, int right, int bottom) {
		String[] names = ROOT_NAMES;
		List<Runnable> actions = new ArrayList<>();
		actions.add(tactic.isEmpty() ? null : () -> enter(Mode.TACTIC));
		actions.add(combat.isEmpty() ? null : () -> enter(Mode.COMBAT));
		actions.add(onEndTurn);
		if (nexusMove != null) {
			actions.add(stardustTuning.getNova() > 0 ? () -> enter(Mode.NEXUS) : null);			//	Chưa có nova nào thì mờ, không bấm được
		}

		Color[] rootTop = {CELL_TOP, COMBAT_TOP, END_TOP, NEXUS_TOP};							//	Màu nền của Tactic / Combat / End
		Color[] rootBottom = {CELL_BOTTOM, COMBAT_BOTTOM, END_BOTTOM, NEXUS_BOTTOM};
		Point[] triangle = cluster.triangleCenters(right, bottom);
		Point[] rowCenters = rootCenters(right, bottom);		//	Tactic (dưới trái), Combat (trên trái), End (phải, giữa)
		List<Polygon> shapes = new ArrayList<>();
		List<Point> centers = new ArrayList<>();
		for (int i = 0; i < rootCount(); i++) {
			Point c = rowCenters[i];
			Polygon shape = cluster.shape(c.x, c.y, 0);
			centers.add(c);
			shapes.add(shape);
			paintCellBackground(g, shape, c, rootTop[i], rootBottom[i]);
		}

		for (int i = 0; i < rootCount(); i++) {
			if (actions.get(i) == null) {
				g.setColor(new Color(0, 0, 0, 140));
				g.fillPolygon(shapes.get(i));
			} else if (i == focus) {
				g.setColor(new Color(255, 255, 255, 45));							//	Ô đang chọn sáng nhẹ
				g.fillPolygon(shapes.get(i));
			}
			Point c = centers.get(i);
			if (rootIcons[i].isEmpty()) {
				paintName(g, c, names[i]);
			} else {															//	Có icon: chỉ hiện icon ở giữa ô, không có chữ
				rootIcons[i].paint(g, c.x, c.y, ICON_SIZE);
			}
		}

		List<ActionHit> hits = new ArrayList<>();
		if (onFlee != null) {
			hits.add(paintAction(g, new Point(triangle[0].x - cluster.width() / 3, triangle[0].y), List.of("Bỏ chạy"), FLEE_TOP, FLEE_BOTTOM, onFlee, ACTION_SCALE, false));
		}

		actionHits = hits;
		rootActions = actions;
		moveShapes = shapes;
		moveCenters = centers;
	}

	//	Nhóm đang mở: nút Combat/Tactic giữ nguyên chỗ (bấm lần nữa thì thu vào), các chiêu nổi ra quanh nút đó
	private void paintMoves(Graphics2D g, BattleTurn turn, int right, int bottom) {
		boolean combatOpen = (mode == Mode.COMBAT || mode == Mode.RANK);
		boolean nexusOpen = (mode == Mode.NEXUS);
		int rootIndex = nexusOpen ? NEXUS_INDEX : (combatOpen ? COMBAT_INDEX : 0);
		Point hub = rootCenters(right, bottom)[rootIndex];
		Point[] targets = nexusOpen ? cluster.fanAt(hub, shownMoves.size(), FAN_NEXUS)
				: (mode == Mode.RANK)
				? cluster.fanAt(hub, shownMoves.size(), HexCluster.FAN_RANK)			//	Rank 1 chéo trái trên, 2 chéo trái dưới, 3 dưới
				: cluster.fanAround(hub, shownMoves.size(), combatOpen ? HexCluster.FAN_FULL : HexCluster.FAN_UPPER);
		Color top = nexusOpen ? NEXUS_TOP : (combatOpen ? COMBAT_TOP : CELL_TOP);
		Color bottomColor = nexusOpen ? NEXUS_BOTTOM : (combatOpen ? COMBAT_BOTTOM : CELL_BOTTOM);
		long now = System.nanoTime();
		long elapsed = now - openedAt;
		long closing = (closingAt == 0) ? -1 : now - closingAt;						//	>= 0: đang thu vào
		int count = shownMoves.size();

		List<Polygon> shapes = new ArrayList<>();
		List<Point> centers = new ArrayList<>();
		float[] pop = new float[shownMoves.size()];									//	0 = còn nằm dưới nút gốc, 1 = đã nổi ra đủ
		for (int i = 0; i < shownMoves.size(); i++) {
			double t;
			double e;
			if (closing >= 0) {														//	Thu vào: ô cuối chui trước, ô số 1 chui sau cùng (ngược với lúc nổi ra)
				t = 1 - Math.max(0, Math.min(1, (double) (closing - (count - 1 - i) * POP_STAGGER_NANOS) / POP_NANOS));
				e = t * t * (3 - 2 * t);
			} else {
				t = Math.max(0, Math.min(1, (double) (elapsed - i * POP_STAGGER_NANOS) / POP_NANOS));
				e = easeOutBack(t);
			}
			pop[i] = (float) Math.min(1, t * 1.6);										//	Độ đậm của chữ/ô: hiện nhanh hơn chuyển động
			Point c = new Point(
					(int) Math.round(hub.x + (targets[i].x - hub.x) * e),
					(int) Math.round(hub.y + (targets[i].y - hub.y) * e));
			int radius = (int) Math.round(CELL_RADIUS * Math.min(1.0, Math.max(0.15, e)));
			centers.add(c);
			shapes.add(cluster.shape(c.x, c.y, CELL_RADIUS - radius));
		}

		Composite old = g.getComposite();
		for (int i = shownMoves.size() - 1; i >= 0; i--) {							//	Nền các ô chiêu (ô số 1 vẽ sau cùng, nằm trên)
			g.setComposite(AlphaComposite.SrcOver.derive(pop[i]));
			MoveTypeStyle style = styleOf(shownMoves.get(i));
			if (style == null) {
				paintCellBackground(g, shapes.get(i), centers.get(i), top, bottomColor);
			} else {															//	Chiêu có hệ: màu theo hệ, viền cùng màu tối hơn, hình hệ chìm ở giữa
				paintTypedCell(g, shapes.get(i), centers.get(i), style);
			}
			if (shownMoves.get(i) instanceof ResonanceMove) {						//	Chiêu Resonance: dải sáng vàng nhạt - tím chạy quanh viền
				BorderShimmer.paint(g, shapes.get(i), centers.get(i), EDGE_WIDTH, System.nanoTime());
			}
		}
		g.setComposite(old);

		for (int i = 0; i < shownMoves.size(); i++) {								//	Chữ, rank và lớp mờ (hiện dần khi đang nổi)
			Move move = shownMoves.get(i);
			Point c = centers.get(i);
			g.setComposite(AlphaComposite.SrcOver.derive(pop[i] * pop[i]));

			if (!usableAt(turn, i)) {
				g.setColor(new Color(0, 0, 0, 140));								//	Không dùng được: làm mờ và bỏ khỏi vùng bấm
				g.fillPolygon(shapes.get(i));
			}
			if (i == focus) {
				g.setColor(new Color(255, 255, 255, 45));							//	Ô đang chọn sáng nhẹ
				g.fillPolygon(shapes.get(i));
			}
			MoveTypeStyle style = styleOf(move);
			if (style == null) {
				paintName(g, c, labelAt(turn, i));
			} else {															//	Tên chiêu đúng giữa ô, viền chữ + bóng đổ cùng tông màu hệ
				paintName(g, c, labelAt(turn, i), style.getOutline(), style.getShadow(), 0, true);
			}
			if (move instanceof TacticMove tacticMove) {
				paintTacticPoint(g, turn, tacticMove, c);
			}
		}
		g.setComposite(old);

		//	Nút gốc vẽ sau cùng, đè lên cả chữ, để các chiêu như chui ra / chui vào dưới nút
		Polygon hubShape = cluster.shape(hub.x, hub.y, 0);
		paintCellBackground(g, hubShape, hub, top, bottomColor);
		if (rootIcons[rootIndex].isEmpty()) {
			paintName(g, hub, ROOT_NAMES[rootIndex]);
		} else {
			rootIcons[rootIndex].paint(g, hub.x, hub.y, ICON_SIZE);
		}
		if (hotAction == backAction) {
			g.setColor(new Color(255, 255, 255, 45));
			g.fillPolygon(hubShape);
		}

		actionHits = List.of(new ActionHit(hubShape, backAction));
		moveShapes = shapes;
		moveCenters = centers;
	}

	//	Chuyển động "nổi ra": vọt quá đích một chút rồi lùi về
	private static double easeOutBack(double t) {
		double c1 = 1.70158;
		double c3 = c1 + 1;
		return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
	}

	//	Ô chức năng: lục giác nhỏ cùng phong cách với ô chiêu nhưng khác màu, chữ ở giữa
	private ActionHit paintAction(Graphics2D g, Point c, List<String> lines,
								  Color top, Color bottomColor, Runnable action, double scale, boolean solid) {
		int radius = (int) (CELL_RADIUS * scale);
		Polygon shape = cluster.shape(c.x, c.y, CELL_RADIUS - radius);

		boolean hot = (hotAction == action);
		if (solid || hot) {															//	Kiểu "tàng hình" (solid = false): bình thường chỉ có chữ + viền mờ, rê chuột vào mới hiện nền
			g.setPaint(new GradientPaint(c.x, c.y - radius, hot ? top.brighter() : top, c.x, c.y + radius, bottomColor));
			g.fillPolygon(shape);
		}
		g.setStroke(new BasicStroke(solid || hot ? EDGE_WIDTH : 1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(solid || hot ? edgeOf(top, bottomColor) : new Color(255, 255, 255, 55));
		g.drawPolygon(shape);
		g.setStroke(new BasicStroke(1f));

		float size = solid ? 15f : 12f;
		g.setFont(g.getFont().deriveFont(Font.BOLD, size));
		FontMetrics fm = g.getFontMetrics();
		int lineHeight = fm.getHeight() - 3;
		int baseline = c.y - (lines.size() - 1) * lineHeight / 2 + fm.getAscent() / 2 - 2;
		for (String line : lines) {
			drawOutlined(g, line, c.x - fm.stringWidth(line) / 2, baseline, size, Color.WHITE);
			baseline += lineHeight;
		}
		return new ActionHit(shape, action);
	}

	//	Màu icon: cùng tông với nút nhưng đậm hơn nhiều
	private static Color deeper(Color top, Color bottom) {
		return shade(top, bottom, ICON_DARKNESS);
	}

	//	Màu viền: cùng tông với nút nhưng đậm hơn
	private static Color edgeOf(Color top, Color bottom) {
		return shade(top, bottom, EDGE_DARKNESS);
	}

	private static Color shade(Color top, Color bottom, float factor) {
		int r = (top.getRed() + bottom.getRed()) / 2;
		int g = (top.getGreen() + bottom.getGreen()) / 2;
		int b = (top.getBlue() + bottom.getBlue()) / 2;
		return new Color((int) (r * factor), (int) (g * factor), (int) (b * factor));
	}

	private void paintCellBackground(Graphics2D g, Polygon shape, Point c, Color top, Color bottom) {
		paintCellBackground(g, shape, c, top, bottom, edgeOf(top, bottom));
	}

	private void paintCellBackground(Graphics2D g, Polygon shape, Point c, Color top, Color bottom, Color edge) {
		g.setPaint(new GradientPaint(c.x, c.y - CELL_RADIUS, top, c.x, c.y + CELL_RADIUS, bottom));
		g.fillPolygon(shape);
		g.setStroke(new BasicStroke(EDGE_WIDTH, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(edge);
		g.drawPolygon(shape);
		g.setStroke(new BasicStroke(1f));
	}

	//	Kiểu theo hệ của chiêu; null (chiêu chiến thuật, hệ lạ...) thì dùng màu mặc định của nhóm
	private static MoveTypeStyle styleOf(Move move) {
		if (move instanceof CombatMove combatMove && combatMove.getMoveType() != null) {
			return MoveTypeStyle.of(combatMove.getMoveType().name());
		}
		if (move instanceof StarNexusMove nexus && nexus.getMoveType() != null) {				//	Star Nexus move: màu theo hệ của chiêu gốc
			return MoveTypeStyle.of(nexus.getMoveType().name());
		}
		return null;
	}

	//	Ô chiêu có hệ: ảnh hệ phủ kín toàn bộ phần trong lục giác (cắt bỏ mọi thứ từ viền trở ra), viền vẽ đè lên sau cùng
	private void paintTypedCell(Graphics2D g, Polygon shape, Point c, MoveTypeStyle style) {
		g.setPaint(new GradientPaint(c.x, c.y - CELL_RADIUS, style.getTop(), c.x, c.y + CELL_RADIUS, style.getBottom()));
		g.fillPolygon(shape);											//	Nền dự phòng khi thiếu ảnh

		Shape oldClip = g.getClip();
		g.clip(shape);
		style.getIcon().paint(g, c.x, c.y, Math.round(shape.getBounds().width * TYPE_ICON_SCALE));	//	Ảnh vuông, hình hệ phóng to cho lấp đầy ô; phần thừa ngoài lục giác bị cắt
		g.setClip(oldClip);

		g.setStroke(new BasicStroke(EDGE_WIDTH, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(style.getEdge());
		g.drawPolygon(shape);
		g.setStroke(new BasicStroke(1f));
	}

	private void paintName(Graphics2D g, Point c, String name) {
		paintName(g, c, name, DEFAULT_OUTLINE, null, 6, false);
	}

	//	Tên chiêu (xuống dòng / thu nhỏ chữ nếu dài, được phép tràn viền); lift = nâng chữ lên bấy nhiêu px; shadowColor != null = đổ bóng dưới chữ.
	//	compact = chữ gọn trong một khoảng hẹp, cả khối chữ (tên chiêu, •, tên rank) căn giữa ô; tên dài thì ngắt dòng
	private void paintName(Graphics2D g, Point c, String name, Color outline, Color shadowColor, int lift, boolean compact) {
		g.setFont(ScreenFonts.MOVE.deriveFont(Font.BOLD));													//	Các phép đo / vẽ bên dưới đều derive từ font này
		int maxWidth = (int) (CELL_RADIUS * (compact ? 2.25 : 2.1));				//	Cho phép chữ tràn ra ngoài viền lục giác một chút
		float minSize = compact ? 15f : 12f;
		float size = 18f;
		List<String> lines = wrap(g, name, size, maxWidth);
		while (lines.size() > (compact ? 4 : 3) || widest(g, lines, size) > maxWidth) {
			size -= 1f;
			if (size < minSize) {
				break;
			}
			lines = wrap(g, name, size, maxWidth);
		}

		g.setFont(g.getFont().deriveFont(Font.BOLD, size));
		FontMetrics fm = g.getFontMetrics();
		int lineHeight = fm.getHeight() - (compact ? 3 : 2);						//	Compact: các dòng sát nhau
		int baseline = c.y - lift - (lines.size() - 1) * lineHeight / 2 + fm.getAscent() / 2 - 2;
		for (String line : lines) {
			drawOutlined(g, line, c.x - fm.stringWidth(line) / 2, baseline, size, Color.WHITE, outline, shadowColor);
			baseline += lineHeight;
		}
	}

	//	Chữ có viền tối: vẽ đường viền của chữ trước rồi tô màu chữ đè lên
	private static void drawOutlined(Graphics2D g, String text, int x, int baseline, float size, Color fill) {
		drawOutlined(g, text, x, baseline, size, fill, DEFAULT_OUTLINE, null);
	}

	private static void drawOutlined(Graphics2D g, String text, int x, int baseline, float size, Color fill, Color outlineColor, Color shadowColor) {
		Font font = g.getFont().deriveFont(Font.BOLD, size);
		Shape outline = font.createGlyphVector(g.getFontRenderContext(), text).getOutline(x, baseline);
		Stroke oldStroke = g.getStroke();

		g.setStroke(new BasicStroke(size * 0.28f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		if (shadowColor != null) {												//	Bóng đổ xuống dưới: bản sao viền chữ dịch xuống, màu tối hơn nền
			g.setColor(shadowColor);
			g.fill(java.awt.geom.AffineTransform.getTranslateInstance(0, size * 0.16).createTransformedShape(outline));
			g.draw(java.awt.geom.AffineTransform.getTranslateInstance(0, size * 0.16).createTransformedShape(outline));
		}
		g.setColor(outlineColor);
		g.draw(outline);
		g.setStroke(oldStroke);
		g.setColor(fill);
		g.fill(outline);
	}

	//	Tách tên thành tối đa hai dòng ở khoảng trắng gần giữa nhất khi dài hơn maxWidth
	private static List<String> wrap(Graphics2D g, String text, float size, int maxWidth) {
		int star = connectorIndex(text);
		if (star > 0) {																//	Dạng "tên chiêu • tên rank": ba dòng riêng - tên chiêu / • / tên rank
			List<String> lines = new ArrayList<>();
			FontMetrics fm = g.getFontMetrics(g.getFont().deriveFont(Font.BOLD, size));
			lines.addAll(splitMiddle(fm, text.substring(0, star).trim(), maxWidth));		//	Tên chiêu dài quá thì ngắt thành hai dòng
			lines.add(String.valueOf(BULLET));
			String rankName = text.substring(star + 1).trim();
			if (!rankName.isEmpty()) {
				lines.addAll(splitMiddle(fm, rankName, maxWidth));
			}
			return lines;
		}

		List<String> parts = splitAtSeparator(text);
		if (parts.size() > 1) {
			return parts;
		}

		return splitMiddle(g.getFontMetrics(g.getFont().deriveFont(Font.BOLD, size)), text, maxWidth);
	}

	//	Vừa khung thì giữ một dòng; dài hơn maxWidth thì ngắt ở khoảng trắng gần giữa nhất
	private static List<String> splitMiddle(FontMetrics fm, String text, int maxWidth) {
		if (fm.stringWidth(text) <= maxWidth || !text.contains(" ")) {
			return List.of(text);
		}

		int best = -1;
		for (int i = text.indexOf(' '); i >= 0; i = text.indexOf(' ', i + 1)) {
			if (best < 0 || Math.abs(i - text.length() / 2) < Math.abs(best - text.length() / 2)) {
				best = i;
			}
		}
		return List.of(text.substring(0, best), text.substring(best + 1));
	}

	//	Vị trí dấu nối giữa tên chiêu và tên rank (• hiện tại, ✪ là bản cũ); -1 nếu không có
	private static int connectorIndex(String text) {
		int bullet = text.indexOf(BULLET);
		int star = text.indexOf(STAR);
		return (bullet < 0) ? star : (star < 0 ? bullet : Math.min(bullet, star));
	}

	//	Tách ở dấu nối đầu tiên tìm thấy (bỏ dấu nối); không có dấu nối thì trả nguyên văn
	private static List<String> splitAtSeparator(String text) {
		for (String separator : NAME_SEPARATORS) {
			int at = text.indexOf(separator);
			if (at > 0 && at + separator.length() < text.length()) {
				return List.of(text.substring(0, at).trim(), text.substring(at + separator.length()).trim());
			}
		}
		return List.of(text);
	}

	private static int widest(Graphics2D g, List<String> lines, float size) {
		FontMetrics fm = g.getFontMetrics(g.getFont().deriveFont(Font.BOLD, size));
		int max = 0;
		for (String line : lines) {
			max = Math.max(max, fm.stringWidth(line));
		}
		return max;
	}

	//	Nhãn nút: tên chiêu theo rank đang chọn ở lượt này (chiêu chiến thuật không có rank nên truyền 0)
	private String labelOf(BattleTurn turn, Move move) {
		int rank = move instanceof CombatMove combatMove ? turn.getMasteryRank(combatMove) : 0;
		return moveName.nameOf(move, rank);
	}

	//	Khối chữ nhật bo góc bên trong ô Tactic, sát cạnh dưới: số tactic point còn lại / tối đa của chiêu
	private void paintTacticPoint(Graphics2D g, BattleTurn turn, TacticMove move, Point c) {
		BattleTrainer trainer = turn.getBattleUnit().getPartnerTrainer();
		if (trainer == null) {
			return;
		}

		int points = Math.max(0, trainer.getTacticPoint(move));
		Integer max = trainer.getMaxTacticPoint().get(move.getMoveCode());
		paintBadge(g, c, (max == null) ? String.valueOf(points) : points + "/" + max, points > 0);		//	Còn / tối đa
	}

	//	Khối chữ nhật bo góc xám sát cạnh dưới ô; bright = chữ trắng, ngược lại chữ đỏ nhạt
	private void paintBadge(Graphics2D g, Point c, String text, boolean bright) {
		g.setFont(ScreenFonts.MOVE.deriveFont(Font.BOLD, 15f));
		FontMetrics fm = g.getFontMetrics();
		int height = 18;
		int width = Math.max(54, fm.stringWidth(text) + 28);
		int bottomEdge = (int) Math.round(Math.sqrt(3) * CELL_RADIUS / 2);				//	Nửa chiều cao ô
		int x = c.x - width / 2;
		int y = c.y + bottomEdge - height - 5;											//	Nằm hẳn bên trong ô, cách cạnh dưới một chút

		g.setColor(new Color(62, 66, 80, 235));										//	Không viền, nền xám đậm (đặc như thường), góc bo nhỏ
		g.fillRoundRect(x, y, width, height, 10, 10);
		drawOutlined(g, text, c.x - fm.stringWidth(text) / 2, y + (height + fm.getAscent()) / 2 - 2, 15f,
				bright ? Color.WHITE : new Color(255, 150, 150), new Color(8, 14, 36, 235), null);
	}

	//	Ô i còn dùng được không: ở menu rank thì xét theo rank của ô đó, ở danh sách chiêu thì xét theo rank đang chọn
	private boolean usableAt(BattleTurn turn, int i) {
		if (mode == Mode.NEXUS) {
			return turn.canUseStarNexus(turn.getBattleUnit(), i + 1);
		}
		if (mode == Mode.RANK) {
			return i < rankUsable.length && rankUsable[i];
		}
		return turn.canUse(shownMoves.get(i));
	}

	//	Nhãn ô i: ở menu rank là tên theo rank của ô (tên chiêu • tên rank); ở danh sách chiêu chỉ hiện tên chiêu (phần trước dấu nối)
	private String labelAt(BattleTurn turn, int i) {
		if (mode == Mode.NEXUS) {
			return StardustTuning.labelOf(i + 1);
		}
		if (mode == Mode.RANK) {
			return moveName.nameOf(rankMove, rankNumbers[i]);
		}
		String full = labelOf(turn, shownMoves.get(i));
		int connector = connectorIndex(full);
		return connector > 0 ? full.substring(0, connector).trim() : full;
	}

	//	Mở menu rank của một chiêu: mỗi ô là một rank. Dò rank nào dùng được bằng cách đi từ rank thấp lên cao rồi trả rank đang chọn về như cũ
	private void openRanks(BattleTurn turn, CombatMove move) {
		int count = move.getMoveMasteryRankList().size();
		int original = turn.getMasteryRank(move);

		boolean[] usable = new boolean[count];
		while (turn.decreaseMasteryRank(move)) {
			//	Về rank thấp nhất
		}
		for (int rank = 1; rank <= count; rank++) {
			if (turn.getMasteryRank(move) != rank) {									//	Không lên tới rank này (thiếu ether...): rank này và các rank cao hơn không dùng được
				break;
			}
			usable[rank - 1] = turn.canUse(move);
			if (rank < count && !turn.increaseMasteryRank(move)) {
				break;
			}
		}
		setRank(turn, move, original);

		rankMove = move;
		rankNumbers = new int[count];
		for (int i = 0; i < count; i++) {
			rankNumbers[i] = i + 1;
		}
		rankUsable = usable;
		mode = Mode.RANK;
		closingAt = 0;
		openedAt = System.nanoTime();
		focus = Math.max(0, Math.min(count - 1, original - 1));
	}

	//	Đưa rank đang chọn của chiêu về target bằng các bước tăng / giảm của lượt; true nếu tới đúng rank
	private static boolean setRank(BattleTurn turn, CombatMove move, int target) {
		while (turn.getMasteryRank(move) > target && turn.decreaseMasteryRank(move)) {
			//	Giảm dần
		}
		while (turn.getMasteryRank(move) < target && turn.increaseMasteryRank(move)) {
			//	Tăng dần
		}
		return turn.getMasteryRank(move) == target;
	}

	//	Chọn ô i: ở danh sách chiêu thì chiêu Combat có nhiều rank mở menu rank, còn lại ra đòn luôn; ở menu rank thì chốt rank rồi ra đòn
	private boolean choose(int i) {
		BattleTurn turn = shownTurn;
		if (turn == null || i < 0 || i >= shownMoves.size()) {
			return false;
		}

		if (mode == Mode.NEXUS) {
			if (!usableAt(turn, i) || onNexusPicked == null) {
				return false;
			}
			onNexusPicked.accept(nexusMove, i + 1);
			return true;
		}

		if (mode == Mode.RANK) {
			if (!usableAt(turn, i) || !setRank(turn, rankMove, rankNumbers[i])) {
				return false;
			}
			onMovePicked.accept(rankMove);
			return true;
		}

		Move move = shownMoves.get(i);
		if (move instanceof CombatMove combatMove && combatMove.getMoveMasteryRankList().size() > 1) {
			openRanks(turn, combatMove);
			return true;
		}
		if (!turn.canUse(move)) {
			return false;
		}
		onMovePicked.accept(move);
		return true;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Input																											*/

	/*------------------------------------------------------------------------------------------------------------------
	.	Keyboard																										*/

	//	Dời ô chọn sang ô lục giác kề theo hướng (dx: trái / phải, dy: lên / xuống); đứng yên nếu không có ô nào ở hướng đó
	public void moveFocus(int dx, int dy) {
		if (closingAt != 0) {
			return;
		}
		if (mode == Mode.ROOT) {
			int next = HexCluster.nearestInDirection(moveCenters, focus, dx, dy);	//	Tam giác: ↑/↓ giữa Combat và Tactic, ←/→ giữa hai cột
			if (next >= 0) {
				focus = next;
			}
			return;
		}
		if (shownMoves.isEmpty()) {
			return;
		}

		int target = HexCluster.nearestInDirection(moveCenters, focus, dx, dy);
		if (target >= 0) {
			focus = target;
		}
	}

	//	Chọn chiêu đang tô viền nếu dùng được; true nếu đã chọn
	public boolean activateFocused() {
		if (closingAt != 0) {
			return false;
		}
		if (mode == Mode.ROOT) {													//	Menu gốc: Enter mở nhóm chiêu / kết thúc lượt
			Runnable action = (focus >= 0 && focus < rootActions.size()) ? rootActions.get(focus) : null;
			if (action == null) {
				return false;
			}
			action.run();
			return true;
		}

		return choose(focus);
	}

	//	Chiêu đang được tô viền (bằng phím hoặc chuột); null nếu không có
	public Move focusedMove() {
		List<Move> moves = shownMoves;
		return (focus >= 0 && focus < moves.size()) ? moves.get(focus) : null;
	}

	//	Đổi rank của chiêu đang tô viền (delta -1 / +1); true nếu đã đổi. Chiêu chiến thuật không có rank
	public boolean changeRankOfFocused(int delta) {
		BattleTurn turn = shownTurn;
		return closingAt == 0 && turn != null && focusedMove() instanceof CombatMove move && changeRank(turn, move, delta);
	}

	private static boolean changeRank(BattleTurn turn, CombatMove move, int delta) {
		return delta > 0 ? turn.increaseMasteryRank(move) : turn.decreaseMasteryRank(move);
	}

	//	Rê chuột lên một ô chiêu (hình lục giác) thì dời viền vàng tới đó; true nếu ô chọn đổi (cần vẽ lại)
	public boolean hoverAt(int x, int y) {
		Runnable previous = hotAction;
		hotAction = null;
		for (ActionHit hit : actionHits) {
			if (hit.shape().contains(x, y)) {
				hotAction = hit.action();
			}
		}
		if (previous != hotAction) {
			return true;
		}

		List<Polygon> shapes = moveShapes;
		for (int i = 0; i < shapes.size() && i < moveCenters.size(); i++) {
			if (shapes.get(i).contains(x, y)) {
				boolean changed = (focus != i);
				focus = i;
				return changed;
			}
		}
		return false;
	}

	//	Từ cụm chiêu quay về menu gốc (con trỏ nằm lại nút của nhóm vừa mở); false nếu đang ở menu gốc (để màn hình xử lý Esc như cũ)
	public boolean back() {
		if (mode == Mode.ROOT) {
			return false;
		}

		if (closingAt == 0) {														//	Bắt đầu thu các ô chiêu vào nút; về menu gốc khi thu xong (xem paint)
			closingAt = System.nanoTime();
		}
		return true;
	}

	private void finishClose() {
		closingAt = 0;
		if (mode == Mode.RANK) {													//	Từ menu rank quay về danh sách chiêu (các ô nổi ra lại), con trỏ nằm ở chiêu vừa chọn
			Move picked = rankMove;
			mode = Mode.COMBAT;
			rankMove = null;
			openedAt = System.nanoTime();
			focus = Math.max(0, shownTurn == null ? 0 : comboIndexOf(picked));
			return;
		}
		focus = (mode == Mode.COMBAT) ? COMBAT_INDEX : (mode == Mode.NEXUS ? NEXUS_INDEX : 0);
		mode = Mode.ROOT;
	}

	//	Vị trí của chiêu trong danh sách Combat đang hiển thị lần vẽ gần nhất (0 nếu không thấy)
	private int comboIndexOf(Move move) {
		return Math.max(0, lastCombat.indexOf(move));
	}

	private void enter(Mode next) {
		mode = next;
		closingAt = 0;
		openedAt = System.nanoTime();
		focus = 0;
	}

	public void endTurn() {
		onEndTurn.run();
	}

	public void flee() {
		if (onFlee != null) {
			onFlee.run();
		}
	}

	//	true nếu bấm trúng một nút
	public boolean onClick(int x, int y) {
		if (closingAt != 0) {														//	Đang thu vào: bỏ qua mọi cú bấm
			return true;
		}
		if (mode == Mode.ROOT) {
			List<Polygon> roots = moveShapes;
			for (int i = 0; i < roots.size() && i < rootActions.size(); i++) {
				if (roots.get(i).contains(x, y)) {
					focus = i;
					if (rootActions.get(i) != null) {
						rootActions.get(i).run();
					}
					return true;
				}
			}
		}

		List<Polygon> shapes = moveShapes;
		for (int i = 0; i < shapes.size() && i < shownMoves.size(); i++) {
			if (shapes.get(i).contains(x, y)) {
				focus = i;
				choose(i);																//	Ô mờ (không dùng được) thì bỏ qua
				return true;
			}
		}

		for (ActionHit hit : actionHits) {
			if (hit.shape().contains(x, y)) {
				hit.action().run();
				return true;
			}
		}
		return false;
	}
}