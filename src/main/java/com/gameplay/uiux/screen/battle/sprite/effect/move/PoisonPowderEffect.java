package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #77
public class PoisonPowderEffect extends ImpactEffect {

	public PoisonPowderEffect() {
		super(EffectPalette.POISON, 400, 1200);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 6; k++) {
			double q = Math.max(0, f - k * 0.06);
			Point2D pt = Fx.lerp(o, new Point2D.Double(x, y - 30 * s), Fx.ease(q));
			Fx.glow(g, pt.getX(), pt.getY() + Math.sin(q * 12 + k) * 6 * s, (6 + k) * s, palette.bright(), palette.mid(), 0.6);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Fx.glow(g, x, y - 10 * s, 52 * s, palette.mid(), palette.mid(), 0.32 * a);
		Random rnd = new Random(77);
		for (int i = 0; i < 30; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.35) / 0.65);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 66 * s * (0.5 + q) + Math.sin(q * 7 + i) * 4 * s;
			double by = y - 56 * s + 84 * s * q;
			double r = (1.4 + rnd.nextDouble() * 2) * s;
			Fx.glow(g, bx, by, r * 3, palette.core(), palette.mid(), 0.7 * Math.sin(Math.PI * q));
			g.setColor(Fx.alpha(palette.bright(), 0.9 * Math.sin(Math.PI * q)));
			g.fill(new Ellipse2D.Double(bx - r, by - r, r * 2, r * 2));
		}
		for (int i = 0; i < 3; i++) {
			double q = Fx.clamp((p - 0.4 - i * 0.12) / 0.4);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double sx = x + (i - 1) * 18 * s;
			double sy = y - 22 * s - 20 * s * q;
			double ka = Math.sin(Math.PI * q) * 0.7;
			g.setColor(Fx.alpha(Color.WHITE, ka));
			g.fill(new Ellipse2D.Double(sx - 5 * s, sy - 5 * s, 10 * s, 9 * s));
			g.setColor(Fx.alpha(Color.BLACK, ka));
			g.fill(new Ellipse2D.Double(sx - 3 * s, sy - 2 * s, 2.4 * s, 3 * s));
			g.fill(new Ellipse2D.Double(sx + 0.8 * s, sy - 2 * s, 2.4 * s, 3 * s));
		}
	}

}
