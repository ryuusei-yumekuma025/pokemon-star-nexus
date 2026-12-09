package com.gameplay.uiux.screen.battle.move;

import java.awt.Point;
import java.awt.Polygon;

//	Hình học cụm lục giác (đỉnh nằm ngang) kiểu "hoa": một ô giữa (hub) và vòng 6 ô quanh nó, dán vào góc dưới phải. Chỉ tính toán, không vẽ
//
//	Vị trí (số = slot; 6 = hub ở giữa):
//	          1
//	     0         2
//	          6
//	     5         3
//	          4
public class HexCluster {

	/*------------------------------------------------------------------------------------------------------------------
	.	Constants																										*/

	public static final int MAX = 6;										//	Số ô tối đa của vòng ngoài (chiêu)
	public static final int CENTER = 6;										//	Slot của ô giữa (Quay lại / Bỏ chạy)

	private static final double COS30 = Math.sqrt(3) / 2;
	private static final double[][] DIRECTIONS = {								//	Hướng từ hub tới từng slot (nhân với khoảng cách hai tâm): trái-trên, trên, phải-trên, phải-dưới, dưới, trái-dưới, hub
			{-COS30, -0.5}, {0, -1}, {COS30, -0.5}, {COS30, 0.5}, {0, 1}, {-COS30, 0.5}, {0, 0}
	};

	/*------------------------------------------------------------------------------------------------------------------
	.	Fields																											*/

	private final int radius;												//	Bán kính ô (nửa chiều rộng, từ đỉnh trái sang đỉnh phải)
	private final int gap;													//	Khe giữa hai ô

	/*------------------------------------------------------------------------------------------------------------------
	.	Constructor																										*/

	public HexCluster(int radius, int gap) {
		this.radius = radius;
		this.gap = gap;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Geometry																										*/

	public int radius() {
		return radius;
	}

	private double cellHeight() {
		return Math.sqrt(3) * radius;
	}

	private double spacing() {													//	Khoảng cách giữa tâm hai ô kề nhau
		return cellHeight() + gap;
	}

	//	Chiều rộng cả cụm
	public int width() {
		return (int) Math.ceil(2 * radius + 2 * COS30 * spacing());
	}

	//	Chiều cao cả cụm
	public int height() {
		return (int) Math.ceil(2 * spacing() + cellHeight());
	}

	//	Tâm của slot (0..5 vòng ngoài, CENTER = hub) khi cụm dán vào góc dưới phải tại (right, bottom)
	public Point centerOf(int slot, int right, int bottom) {
		double hubX = right - width() / 2.0;
		double hubY = bottom - height() / 2.0;
		return new Point(
				(int) Math.round(hubX + DIRECTIONS[slot][0] * spacing()),
				(int) Math.round(hubY + DIRECTIONS[slot][1] * spacing()));
	}

	//	Tâm của count ô xếp thành một hàng ngang zigzag (ô phải nhất nằm hàng dưới, ô kế bên nâng lên nửa ô, cứ thế), dán vào góc dưới phải; trả theo thứ tự từ trái sang phải
	public Point[] rowCenters(int count, int right, int bottom) {
		Point[] centers = new Point[count];
		double step = 1.5 * radius + gap;
		for (int k = 0; k < count; k++) {											//	k = 0 là ô phải nhất
			int x = (int) Math.round(right - radius - k * step);
			int y = (int) Math.round(bottom - cellHeight() / 2 - (k % 2 == 1 ? spacing() / 2 : 0));
			centers[count - 1 - k] = new Point(x, y);
		}
		return centers;
	}

	//	Tam giác 3 ô liền khối chỉ sang phải, dán vào góc dưới phải: [0] = ô dưới của cột trái, [1] = ô trên của cột trái, [2] = ô phải (ở giữa chiều cao hai ô kia)
	public Point[] triangleCenters(int right, int bottom) {
		int leftX = (int) Math.round(right - radius - 1.5 * radius - gap);
		int lowY = (int) Math.round(bottom - cellHeight() / 2);
		int highY = (int) Math.round(lowY - spacing());
		return new Point[]{
				new Point(leftX, lowY),
				new Point(leftX, highY),
				new Point(right - radius, (int) Math.round(lowY - spacing() / 2))
		};
	}

	//	Ô gần nhất theo hướng (dx, dy) trong một tập tâm bất kỳ; -1 nếu không có
	public static int nearestInDirection(java.util.List<Point> centers, int index, int dx, int dy) {
		Point from = centers.get(index);
		int best = -1;
		double bestCost = Double.MAX_VALUE;
		for (int j = 0; j < centers.size(); j++) {
			if (j == index) {
				continue;
			}
			double vx = centers.get(j).x - from.x;
			double vy = centers.get(j).y - from.y;
			double along = vx * dx + vy * dy;
			if (along <= 0) {
				continue;
			}
			double cost = along + 2 * (Math.abs(vx * dy) + Math.abs(vy * dx));
			if (cost < bestCost) {
				bestCost = cost;
				best = j;
			}
		}
		return best;
	}

	//	Tâm ô "Quay lại" của quạt chiêu: sát mép phải, đáy cụm quạt chạm đường đáy
	public Point fanHub(int right, int bottom) {
		return new Point(right - radius, (int) Math.round(bottom - cellHeight() / 2 - spacing()));
	}

	//	Các vị trí quanh một ô gốc (đơn vị spacing): đầy đủ 6 chỗ / chỉ phía trên (ô gốc nằm sát đáy màn hình)
	public static final double[][] FAN_FULL = {{-COS30, -0.5}, {-COS30, 0.5}, {0, -1}, {0, 1}, {-2 * COS30, 0}, {-2 * COS30, -1}};
	public static final double[][] FAN_RANK = {{-COS30, -0.5}, {-COS30, 0.5}, {0, 1}, {0, -1}, {-2 * COS30, 0}, {-2 * COS30, -1}};	//	Menu rank: 1 chéo trái trên, 2 chéo trái dưới, 3 dưới (đúng thứ tự, không sắp lại)
	public static final double[][] FAN_UPPER = {{-COS30, -0.5}, {COS30, -0.5}, {0, -1}, {-2 * COS30, 0}};

	//	Tâm của count chiêu xếp thành quạt hướng sang trái quanh ô Quay lại (chéo trái trên, chéo trái dưới, trên, dưới, trái, trái-trên xa).
	//	Trả theo thứ tự đánh số từ trên xuống (cùng độ cao thì ô gần hub hơn đứng trước)
	public Point[] fanCenters(int count, int right, int bottom) {
		return fanAround(fanHub(right, bottom), count, FAN_FULL);
	}

	//	Quanh một ô gốc: ô thứ i đặt đúng ở vị trí offsets[i] (không sắp lại theo độ cao)
	public Point[] fanAt(Point hub, int count, double[][] offsets) {
		int n = Math.min(count, offsets.length);
		Point[] centers = new Point[n];
		for (int i = 0; i < n; i++) {
			centers[i] = new Point(
					(int) Math.round(hub.x + offsets[i][0] * spacing()),
					(int) Math.round(hub.y + offsets[i][1] * spacing()));
		}
		return centers;
	}

	//	Như trên nhưng quanh một ô gốc bất kỳ và bộ vị trí tuỳ chọn (FAN_FULL / FAN_UPPER)
	public Point[] fanAround(Point hub, int count, double[][] offsets) {
		int n = Math.min(count, offsets.length);
		double[][] chosen = new double[n][];
		System.arraycopy(offsets, 0, chosen, 0, n);
		java.util.Arrays.sort(chosen, (a, b) -> a[1] != b[1] ? Double.compare(a[1], b[1]) : Double.compare(b[0], a[0]));

		Point[] centers = new Point[n];
		for (int i = 0; i < n; i++) {
			centers[i] = new Point(
					(int) Math.round(hub.x + chosen[i][0] * spacing()),
					(int) Math.round(hub.y + chosen[i][1] * spacing()));
		}
		return centers;
	}

	//	Hình lục giác đỉnh nằm ngang quanh tâm (cx, cy); thu vào inset px để chừa viền
	public Polygon shape(int cx, int cy, int inset) {
		double r = radius - inset;
		Polygon polygon = new Polygon();
		for (int k = 0; k < 6; k++) {
			double angle = Math.toRadians(60 * k);
			polygon.addPoint((int) Math.round(cx + r * Math.cos(angle)), (int) Math.round(cy + r * Math.sin(angle)));
		}
		return polygon;
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Navigation																										*/

	//	Ô kề theo hướng (dx, dy) tính từ ô index, chỉ xét count ô đầu của vòng ngoài; -1 nếu không có ô nào theo hướng đó
	public int neighbour(int index, int count, int dx, int dy) {
		int[] slots = new int[Math.min(count, MAX)];
		for (int i = 0; i < slots.length; i++) {
			slots[i] = i;
		}
		return neighbour(index, slots, dx, dy);
	}

	//	Như trên nhưng với tập ô tuỳ chọn: slots[i] là slot của ô thứ i
	public int neighbour(int index, int[] slots, int dx, int dy) {
		double[] from = DIRECTIONS[slots[index]];
		int best = -1;
		double bestCost = Double.MAX_VALUE;

		for (int j = 0; j < slots.length; j++) {
			if (j == index) {
				continue;
			}

			double vx = (DIRECTIONS[slots[j]][0] - from[0]) * spacing();
			double vy = (DIRECTIONS[slots[j]][1] - from[1]) * spacing();
			double along = vx * dx + vy * dy;										//	Phải đi đúng chiều bấm
			if (along <= 0) {
				continue;
			}

			double cost = along + 2 * (Math.abs(vx * dy) + Math.abs(vy * dx));	//	Càng lệch ngang so với hướng bấm càng bị phạt
			if (cost < bestCost) {
				bestCost = cost;
				best = j;
			}
		}
		return best;
	}
}