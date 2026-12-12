package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #73
public class LeechSeedEffect extends ImpactEffect {

	public LeechSeedEffect() {
		super(EffectPalette.GRASS, 450, 1400);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.arcPoint(o, new Point2D.Double(x, y), Fx.ease(f), 0.45);
		AffineTransform old = g.getTransform();
		g.translate(pt.getX(), pt.getY());
		g.rotate(f * 12);
		g.setColor(Fx.alpha(palette.core(), 1));
		g.fill(new Ellipse2D.Double(-4 * s, -6 * s, 8 * s, 12 * s));
		g.setStroke(new BasicStroke((float) (1.4 * s)));
		g.setColor(Fx.alpha(palette.mid(), 1));
		g.draw(new Ellipse2D.Double(-4 * s, -6 * s, 8 * s, 12 * s));
		g.setTransform(old);
		Fx.glow(g, pt.getX(), pt.getY(), 10 * s, palette.bright(), palette.mid(), 0.4);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.03));
		double grow = Fx.ease(Math.min(1, p * 2.2));
		g.setColor(Fx.alpha(palette.core(), 0.95 * a));
		g.fill(new Ellipse2D.Double(x - 4 * s, y + 8 * s, 8 * s, 6 * s));
		for (int v = 0; v < 4; v++) {
			double ang = Math.PI * 2 * v / 4 + 0.5;
			Path2D.Double vine = new Path2D.Double();
			for (int i = 0; i <= 22; i++) {
				double q = i / 22.0 * grow;
				double rr = (6 + 30 * q) * s;
				double th = ang + q * 4.5;
				double px = x + Math.cos(th) * rr;
				double py = y + 10 * s - 40 * s * q + Math.sin(th) * rr * 0.4;
				if (i == 0) {
					vine.moveTo(px, py);
				} else {
					vine.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (3.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
			g.draw(vine);
			g.setStroke(new BasicStroke((float) (1.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(vine);
		}
		for (int i = 0; i < 5; i++) {
			double q = Fx.clamp((p - 0.25 - i * 0.07) / 0.3);
			if (q <= 0) {
				continue;
			}
			double lx = x + (i - 2) * 11 * s;
			double ly = y - 14 * s - Math.abs(i - 2) * 4 * s;
			AffineTransform old = g.getTransform();
			g.translate(lx, ly);
			g.rotate((i - 2) * 0.5);
			g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
			g.fill(new Ellipse2D.Double(-3 * s * q, -7 * s * q, 6 * s * q, 14 * s * q));
			g.setTransform(old);
		}
		Fx.glow(g, x, y, 40 * s, palette.core(), palette.mid(), 0.25 * a);
	}

}
