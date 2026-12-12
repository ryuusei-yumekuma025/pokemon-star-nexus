package com.gameplay.uiux.screen.battle.sprite.effect.archetype;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

//	Hàm vẽ nhỏ dùng chung cho các hiệu ứng (quầng sáng, vòng sóng, tia toé, nội suy, easing)
public final class Fx {

	private Fx() {
	}

	public static double clamp(double p) {
		return Math.max(0, Math.min(1, p));
	}

	//	Chậm dần về cuối (0..1 -> 0..1)
	public static double ease(double p) {
		double q = 1 - clamp(p);
		return 1 - q * q * q;
	}

	public static Color alpha(Color c, double a) {
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) Math.round(255 * clamp(a)));
	}

	public static Point2D lerp(Point2D a, Point2D b, double p) {
		return new Point2D.Double(a.getX() + (b.getX() - a.getX()) * p, a.getY() + (b.getY() - a.getY()) * p);
	}

	//	Quầng sáng tròn mờ dần ra rìa
	public static void glow(Graphics2D g, double x, double y, double r, Color inner, Color outer, double a) {
		if (r < 1 || a <= 0) {
			return;
		}
		g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float) r, new float[]{0f, 0.45f, 1f},
				new Color[]{alpha(inner, a), alpha(outer, a * 0.55), alpha(outer, 0)}));
		g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
	}

	//	Vòng sóng; squash < 1 để dẹt theo phối cảnh
	public static void ring(Graphics2D g, double x, double y, double r, double width, Color c, double a, double squash) {
		if (r < 1 || a <= 0) {
			return;
		}
		g.setStroke(new BasicStroke((float) Math.max(0.5, width), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c, a));
		g.draw(new Ellipse2D.Double(x - r, y - r * squash, 2 * r, 2 * r * squash));
	}

	//	Tia toé ra từ tâm; p = tiến độ 0..1 (tia bay ra rồi mờ)
	public static void sparks(Graphics2D g, double x, double y, int count, long seed, double p, double reach, double len, double width, Color c) {
		Random rnd = new Random(seed);
		g.setStroke(new BasicStroke((float) Math.max(0.5, width), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c, 1 - p));
		for (int i = 0; i < count; i++) {
			double ang = Math.PI * 2 * i / count + rnd.nextDouble() * 0.5;
			double from = reach * (0.2 + 0.6 * ease(p));
			double to = from + len * (1 - p);
			g.draw(new Line2D.Double(x + Math.cos(ang) * from, y + Math.sin(ang) * from, x + Math.cos(ang) * to, y + Math.sin(ang) * to));
		}
	}

	/*------------------------------------------------------------------------------------------------------------------
	.	Hình dùng lại cho các hiệu ứng riêng																			*/

	//	Vệt sáng ba lớp (quầng, viền, lõi)
	public static void streak(Graphics2D g, double x0, double y0, double x1, double y1, double w, EffectPalette c, double a) {
		if (a <= 0) {
			return;
		}
		Line2D line = new Line2D.Double(x0, y0, x1, y1);
		g.setStroke(new BasicStroke((float) (w * 2.2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c.mid(), 0.35 * a));
		g.draw(line);
		g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c.bright(), 0.85 * a));
		g.draw(line);
		g.setStroke(new BasicStroke((float) Math.max(0.8, w * 0.4), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c.core(), a));
		g.draw(line);
	}

	//	Cung ba lớp (vệt chém / sóng cong)
	public static void swish(Graphics2D g, double cx, double cy, double r, double startDeg, double extentDeg, double w, EffectPalette c, double a) {
		if (a <= 0 || extentDeg == 0) {
			return;
		}
		Arc2D arc = new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, startDeg, extentDeg, Arc2D.OPEN);
		g.setStroke(new BasicStroke((float) (w * 2), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c.mid(), 0.35 * a));
		g.draw(arc);
		g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c.bright(), 0.85 * a));
		g.draw(arc);
		g.setStroke(new BasicStroke((float) Math.max(0.8, w * 0.4), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c.core(), a));
		g.draw(arc);
	}

	//	Sao nhọn kiểu truyện tranh
	public static void star(Graphics2D g, double x, double y, double r, int points, Color fill, Color edge, double a) {
		if (r < 1 || a <= 0) {
			return;
		}
		int n = points * 2;
		int[] xs = new int[n];
		int[] ys = new int[n];
		for (int i = 0; i < n; i++) {
			double ang = Math.PI * 2 * i / n - Math.PI / 2;
			double rad = (i % 2 == 0) ? r : r * 0.45;
			xs[i] = (int) Math.round(x + Math.cos(ang) * rad);
			ys[i] = (int) Math.round(y + Math.sin(ang) * rad * 0.9);
		}
		g.setColor(alpha(fill, 0.85 * a));
		g.fillPolygon(xs, ys, n);
		g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(edge, a));
		g.drawPolygon(xs, ys, n);
	}

	//	Hình thoi / mảnh tinh thể xoay quanh tâm
	public static void diamond(Graphics2D g, double x, double y, double r, double rot, Color fill, Color edge, double a) {
		if (r < 1 || a <= 0) {
			return;
		}
		AffineTransform old = g.getTransform();
		g.translate(x, y);
		g.rotate(rot);
		int[] xs = {0, (int) (r * 0.45), 0, (int) (-r * 0.45)};
		int[] ys = {(int) -r, 0, (int) r, 0};
		g.setColor(alpha(fill, 0.85 * a));
		g.fillPolygon(xs, ys, 4);
		g.setStroke(new BasicStroke(1.5f));
		g.setColor(alpha(edge, a));
		g.drawPolygon(xs, ys, 4);
		g.setTransform(old);
	}

	//	Nắm đấm đơn giản (hộp bo tròn + bốn đốt ngón), hướng theo angle
	public static void fist(Graphics2D g, double x, double y, double u, EffectPalette c, double a, double angle) {
		if (a <= 0) {
			return;
		}
		AffineTransform old = g.getTransform();
		g.translate(x, y);
		g.rotate(angle);
		g.setColor(alpha(c.mid(), a));
		g.fill(new RoundRectangle2D.Double(-12 * u, -9 * u, 24 * u, 18 * u, 8 * u, 8 * u));
		for (int i = 0; i < 4; i++) {
			g.fill(new Ellipse2D.Double((-11 + i * 5.6) * u, -14 * u, 5.4 * u, 7 * u));
		}
		g.setStroke(new BasicStroke((float) (1.6 * u)));
		g.setColor(alpha(c.bright(), a));
		g.draw(new RoundRectangle2D.Double(-12 * u, -9 * u, 24 * u, 18 * u, 8 * u, 8 * u));
		g.setColor(alpha(c.core(), 0.6 * a));
		g.fill(new Ellipse2D.Double(-6 * u, -6 * u, 9 * u, 4 * u));
		g.setTransform(old);
	}

	//	Tia sét gấp khúc từ (x0,y0) tới (x1,y1)
	public static void bolt(Graphics2D g, double x0, double y0, double x1, double y1, long seed, double amp, double w, EffectPalette c, double a) {
		if (a <= 0) {
			return;
		}
		Random rnd = new Random(seed);
		double dx = x1 - x0;
		double dy = y1 - y0;
		double len = Math.max(1, Math.hypot(dx, dy));
		double nx = -dy / len;
		double ny = dx / len;
		Path2D.Double path = new Path2D.Double();
		path.moveTo(x0, y0);
		int n = 7;
		for (int i = 1; i < n; i++) {
			double off = (rnd.nextDouble() - 0.5) * 2 * amp;
			path.lineTo(x0 + dx * i / n + nx * off, y0 + dy * i / n + ny * off);
		}
		path.lineTo(x1, y1);
		g.setStroke(new BasicStroke((float) (w * 2.4), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c.mid(), 0.35 * a));
		g.draw(path);
		g.setStroke(new BasicStroke((float) w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(c.core(), a));
		g.draw(path);
	}

	//	Nốt nhạc
	public static void note(Graphics2D g, double x, double y, double u, Color c, double a) {
		if (a <= 0) {
			return;
		}
		g.setColor(alpha(c, a));
		g.fill(new Ellipse2D.Double(x - 4 * u, y - 3 * u, 8 * u, 6 * u));
		g.setStroke(new BasicStroke((float) (1.8 * u), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Line2D.Double(x + 3.4 * u, y, x + 3.4 * u, y - 14 * u));
		g.draw(new Line2D.Double(x + 3.4 * u, y - 14 * u, x + 8 * u, y - 10 * u));
	}

	//	Điểm trên đường bay vồng từ a tới b (p = 0..1, arc = độ vồng pixel)
	public static Point2D arcPoint(Point2D a, Point2D b, double p, double arc) {
		Point2D l = lerp(a, b, p);
		return new Point2D.Double(l.getX(), l.getY() - Math.sin(Math.PI * p) * arc);
	}

	//	Hình trái tim (r = nửa chiều rộng), có viền
	public static void heart(Graphics2D g, double x, double y, double r, Color fill, Color edge, double a) {
		if (r < 0.5 || a <= 0) {
			return;
		}
		Path2D.Double h = new Path2D.Double();
		h.moveTo(x, y + r * 0.95);
		h.curveTo(x - r * 1.5, y + r * 0.1, x - r * 0.9, y - r * 1.0, x, y - r * 0.35);
		h.curveTo(x + r * 0.9, y - r * 1.0, x + r * 1.5, y + r * 0.1, x, y + r * 0.95);
		h.closePath();
		g.setColor(alpha(fill, a));
		g.fill(h);
		g.setStroke(new BasicStroke((float) Math.max(0.8, r * 0.14), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(alpha(edge, a));
		g.draw(h);
	}
}
