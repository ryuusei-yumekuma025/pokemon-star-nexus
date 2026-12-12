package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #147
public class SporeEffect extends ImpactEffect {

	public SporeEffect() {
		super(EffectPalette.GRASS, 300, 1100);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 5; k++) {
			double q = Math.max(0, f - k * 0.06);
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y - 40 * s), Fx.ease(q));
			Fx.glow(g, pt.getX(), pt.getY(), 6 * s, palette.core(), palette.bright(), 0.7);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y - 6 * s, 50 * s, palette.bright(), palette.mid(), 0.3 * a);
		Random rnd = new Random(147);
		for (int i = 0; i < 26; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.35) / 0.65);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 60 * s * (0.4 + q) + Math.sin(q * 8 + i) * 4 * s;
			double by = y - 54 * s + 80 * s * q;
			double r = (1.6 + rnd.nextDouble() * 2.2) * s;
			Fx.glow(g, bx, by, r * 3, palette.core(), palette.bright(), 0.85 * Math.sin(Math.PI * q));
			g.setColor(Fx.alpha(palette.core(), Math.sin(Math.PI * q)));
			g.fill(new Ellipse2D.Double(bx - r * 0.6, by - r * 0.6, r * 1.2, r * 1.2));
		}
		double cap = Fx.ease(Math.min(1, p * 4)) * (1 - Fx.clamp((p - 0.5) / 0.3));
		if (cap > 0.02) {
			g.setColor(Fx.alpha(palette.mid(), 0.85 * cap));
			g.fill(new Arc2D.Double(x - 16 * s, y - 70 * s, 32 * s, 24 * s, 0, 180, Arc2D.CHORD));
			g.setColor(Fx.alpha(palette.core(), 0.9 * cap));
			g.fill(new Ellipse2D.Double(x - 8 * s, y - 62 * s, 5 * s, 5 * s));
			g.fill(new Ellipse2D.Double(x + 4 * s, y - 59 * s, 4 * s, 4 * s));
		}
	}

}
