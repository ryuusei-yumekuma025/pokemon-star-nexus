package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #169
public class SpiderWebEffect extends ImpactEffect {

	public SpiderWebEffect() {
		super(EffectPalette.STEEL, 500, 1100);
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
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Path2D.Double thread = new Path2D.Double();
		thread.moveTo(o.getX(), o.getY());
		thread.lineTo(pt.getX(), pt.getY());
		g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.8));
		g.draw(thread);
		Fx.glow(g, pt.getX(), pt.getY(), 8 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		double e = Fx.ease(Math.min(1, p * 2.4));
		int spokes = 9;
		double R = 46 * s * e;
		g.setStroke(new BasicStroke((float) (1.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
		for (int i = 0; i < spokes; i++) {
			double ang = Math.PI * 2 * i / spokes;
			g.draw(new Line2D.Double(x, y, x + Math.cos(ang) * R, y + Math.sin(ang) * R * 0.85));
		}
		for (int ring = 1; ring <= 4; ring++) {
			double rr = R * ring / 4.0;
			Path2D.Double poly = new Path2D.Double();
			for (int i = 0; i <= spokes; i++) {
				double ang = Math.PI * 2 * i / spokes;
				double sag = 0.88 + 0.12 * Math.cos(i * Math.PI * 2 / spokes * 0);
				double px = x + Math.cos(ang) * rr * (i % 2 == 0 ? 1 : sag);
				double py = y + Math.sin(ang) * rr * 0.85 * (i % 2 == 0 ? 1 : sag);
				if (i == 0) {
					poly.moveTo(px, py);
				} else {
					poly.quadTo((x + px) * 0.5 + (px - x) * 0.04, (y + py) * 0.5 + (py - y) * 0.04, px, py);
				}
			}
			g.setColor(Fx.alpha(palette.core(), 0.8 * a));
			g.draw(poly);
		}
		Fx.glow(g, x, y, 14 * s, palette.core(), palette.bright(), 0.6 * a);
		Random rnd = new Random(169);
		for (int i = 0; i < 6; i++) {
			double ang = rnd.nextDouble() * Math.PI * 2;
			double rr = (8 + rnd.nextDouble() * 36) * s * e;
			Fx.glow(g, x + Math.cos(ang) * rr, y + Math.sin(ang) * rr * 0.85, 3 * s, Color.WHITE, palette.bright(), 0.7 * a);
		}
	}

}
