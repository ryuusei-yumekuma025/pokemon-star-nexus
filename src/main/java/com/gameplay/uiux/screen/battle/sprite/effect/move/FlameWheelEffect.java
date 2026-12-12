package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #172
public class FlameWheelEffect extends ImpactEffect {

	public FlameWheelEffect() {
		super(EffectPalette.FIRE, 700, 900);
	}

	@Override
	protected void paintCharge(Graphics2D g, EffectScene scene, double p) {
		Fx.glow(g, scene.origin().getX(), scene.origin().getY(), 16 * scene.scale() * (0.35 + 0.65 * p), palette.core(), palette.mid(), 0.35 + 0.55 * p);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		double formEnd = FORM_SHARE;
		double form = Fx.ease(Math.min(1, f / formEnd));
		double charge = f <= formEnd ? 0 : Fx.ease((f - formEnd) / (1 - formEnd));
		double r = 18 * s * form;
		Point2D end = new Point2D.Double(x, y);
		Point2D c = Fx.lerp(o, end, charge);
		double cx = c.getX();
		double cy = c.getY();
		double dx = end.getX() - o.getX();
		double dy = end.getY() - o.getY();
		double len = Math.max(1, Math.hypot(dx, dy));
		double ux = dx / len;
		double uy = dy / len;
		double travelAng = Math.atan2(dy, dx);
		double rot = (f <= formEnd ? f * 50 : formEnd * 50 + len * charge / Math.max(1, r) * 1.2);

		for (int k = 9; k >= 1; k--) {
			double q = Math.max(0, charge - k * 0.03);
			Point2D tp = Fx.lerp(o, end, q);
			double rr = (r * 0.9) * (1 - k / 11.0);
			Fx.glow(g, tp.getX(), tp.getY(), rr * 1.8, palette.core(), palette.mid(), 0.5 * (1 - k / 10.0) * Math.min(1, charge * 6));
		}
		Fx.glow(g, cx, cy, r * 2.6, palette.mid(), palette.mid(), 0.5 * form);
		Fx.streak(g, cx - ux * 70 * s * Math.min(1, charge * 4), cy - uy * 70 * s * Math.min(1, charge * 4), cx, cy, 14 * s * form, palette, 0.55 * Math.min(1, charge * 6));

		int tongues = 10;
		for (int i = 0; i < tongues; i++) {
			double ang = rot + Math.PI * 2 * i / tongues;
			double bx = cx + Math.cos(ang) * r;
			double by = cy + Math.sin(ang) * r;
			double lick = (0.7 + 0.3 * Math.sin(f * 40 + i * 1.9)) * (11 + (i % 2) * 4) * s * form;
			double back = (charge > 0 ? 0.6 : 0.0);
			double tx = bx + Math.cos(ang - 0.9) * lick - ux * lick * back;
			double ty = by + Math.sin(ang - 0.9) * lick - uy * lick * back;
			g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.8));
			g.draw(new Line2D.Double(bx, by, tx, ty));
			g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), 0.95));
			g.draw(new Line2D.Double(bx, by, bx + (tx - bx) * 0.7, by + (ty - by) * 0.7));
		}
		g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.95));
		g.draw(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
		g.setStroke(new BasicStroke((float) (1.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 0.9));
		g.draw(new Ellipse2D.Double(cx - r * 0.82, cy - r * 0.82, r * 1.64, r * 1.64));
		for (int i = 0; i < 4; i++) {
			double ang = rot + Math.PI * i / 2;
			g.setColor(Fx.alpha(palette.mid(), 0.85));
			g.draw(new Line2D.Double(cx, cy, cx + Math.cos(ang) * r * 0.9, cy + Math.sin(ang) * r * 0.9));
		}
		Fx.glow(g, cx, cy, r * 0.5, Color.WHITE, palette.core(), 0.9 * form);
		Random srnd = new Random(1720);
		for (int i = 0; i < 10; i++) {
			double q = Fx.clamp(charge - srnd.nextDouble() * 0.25);
			Point2D sp = Fx.lerp(o, end, q);
			double life = ((f * 3 + srnd.nextDouble()) % 1);
			double side = (srnd.nextDouble() - 0.5) * 22 * s;
			Fx.glow(g, sp.getX() - uy * side - ux * 10 * s * life, sp.getY() + ux * side - uy * 10 * s * life, 2.2 * s, palette.core(), palette.bright(), 0.85 * (1 - life) * form);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		Fx.glow(g, x, y, 54 * s, palette.core(), palette.mid(), 0.7 * Math.max(0, 1 - p * 2));
		Fx.star(g, x, y, 34 * s * (0.5 + 0.7 * Fx.ease(Math.min(1, p * 2.5))), 10, palette.bright(), palette.mid(), a);
		Fx.ring(g, x, y + 6 * s, 56 * s * Fx.ease(p), 5 * s * (1 - p) + 1, palette.bright(), 0.9 * a, 0.4);
		Fx.sparks(g, x, y, 12, 172, p, 40 * s, 22 * s, 2.6 * s, palette.bright());
	}


	private static final double FORM_SHARE = 0.22;								//	Phần đầu pha bay để bánh xe thành hình tại chỗ, sau đó lao thẳng tới mục tiêu

}