package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #188
public class SludgeBombEffect extends ImpactEffect {

	public SludgeBombEffect() {
		super(EffectPalette.SLUDGE, 480, 1000);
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
		Fx.glow(g, pt.getX(), pt.getY(), 15 * s, palette.core(), palette.mid(), 0.8);
		g.setColor(Fx.alpha(palette.mid(), 0.95));
		g.fill(new Ellipse2D.Double(pt.getX() - 9 * s, pt.getY() - 9 * s, 18 * s, 18 * s));
		g.setColor(Fx.alpha(palette.bright(), 0.9));
		g.fill(new Ellipse2D.Double(pt.getX() - 5 * s, pt.getY() - 6 * s, 7 * s, 7 * s));
		for (int k = 1; k <= 3; k++) {
			Point2D tr = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(Math.max(0, f - k * 0.04)));
			g.setColor(Fx.alpha(palette.mid(), 0.5 / k));
			g.fill(new Ellipse2D.Double(tr.getX() - 5 * s, tr.getY() - 5 * s + k * 3 * s, 10 * s, 10 * s));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double e = Fx.ease(Math.min(1, p * 3));
		double a = 1 - Fx.clamp((p - 0.55) / 0.45);
		Fx.glow(g, x, y, 62 * s * e, palette.bright(), palette.mid(), 0.7 * Math.max(0, 1 - p * 1.6));
		g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
		g.fill(new Ellipse2D.Double(x - 30 * s * e, y - 12 * s * e, 60 * s * e, 24 * s * e));
		g.setColor(Fx.alpha(palette.bright(), 0.8 * a));
		g.fill(new Ellipse2D.Double(x - 20 * s * e, y - 8 * s * e, 40 * s * e, 12 * s * e));
		Random rnd = new Random(188);
		for (int i = 0; i < 12; i++) {
			double ang = Math.PI * (1 + rnd.nextDouble());
			double sp = (18 + rnd.nextDouble() * 44) * s;
			double r = (3 + rnd.nextDouble() * 5) * s;
			double bx = x + Math.cos(ang) * sp * Fx.ease(p);
			double by = y + Math.sin(ang) * sp * 1.2 * Fx.ease(p) + 40 * s * p * p;
			g.setColor(Fx.alpha(palette.mid(), 0.9 * a));
			g.fill(new Ellipse2D.Double(bx - r, by - r, r * 2, r * 2));
			g.setColor(Fx.alpha(palette.core(), 0.8 * a));
			g.fill(new Ellipse2D.Double(bx - r * 0.4, by - r * 0.5, r * 0.6, r * 0.6));
		}
		for (int i = 0; i < 5; i++) {
			double q = Fx.clamp((p - 0.3 - rnd.nextDouble() * 0.3) / 0.5);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 40 * s;
			g.setStroke(new BasicStroke((float) (1.3 * s)));
			g.setColor(Fx.alpha(palette.core(), Math.sin(Math.PI * q)));
			g.draw(new Ellipse2D.Double(bx - 3 * s, y - 14 * s * q - 3 * s, 6 * s, 6 * s));
		}
		Fx.ring(g, x, y + 6 * s, 52 * s * Fx.ease(p), 4 * s * (1 - p) + 1, palette.bright(), 0.8 * (1 - p), 0.4);
	}

}
