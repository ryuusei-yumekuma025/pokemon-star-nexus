package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #92
public class ToxicEffect extends ImpactEffect {

	public ToxicEffect() {
		super(EffectPalette.POISON, 400, 1400);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 8 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.03));
		double gy = y + 16 * s;
		Random rnd = new Random(92);
		double puddle = Fx.ease(Fx.clamp((p - 0.25) / 0.4));
		g.setPaint(new RadialGradientPaint(new Point2D.Double(x, gy), (float) (34 * s * puddle + 1), new float[]{0f, 1f}, new Color[]{Fx.alpha(palette.mid(), 0.85 * a), Fx.alpha(palette.mid(), 0)}));
		g.fill(new Ellipse2D.Double(x - 34 * s * puddle, gy - 12 * s * puddle, 68 * s * puddle, 24 * s * puddle));
		for (int i = 0; i < 10; i++) {
			double q = Fx.clamp((p * 1.4 - rnd.nextDouble() * 0.6) / 0.4);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double dx = x + (rnd.nextDouble() - 0.5) * 56 * s;
			double dy = y - 60 * s + (gy - (y - 60 * s)) * q * q;
			g.setColor(Fx.alpha(palette.mid(), 0.95));
			g.fill(new Ellipse2D.Double(dx - 3.4 * s, dy - 5 * s, 6.8 * s, 9 * s));
			g.setColor(Fx.alpha(palette.core(), 0.9));
			g.fill(new Ellipse2D.Double(dx - 1.2 * s, dy - 3 * s, 2.6 * s, 3 * s));
			if (q > 0.92) {
				Fx.ring(g, dx, gy, 8 * s, 1.6 * s, palette.bright(), 0.8, 0.4);
			}
		}
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - 0.35 - rnd.nextDouble() * 0.3) / 0.5);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double r = (2.4 + rnd.nextDouble() * 3.4) * s;
			g.setStroke(new BasicStroke((float) (1.4 * s)));
			g.setColor(Fx.alpha(palette.core(), 0.9 * Math.sin(Math.PI * q)));
			g.draw(new Ellipse2D.Double(x + (rnd.nextDouble() - 0.5) * 44 * s - r, gy - 30 * s * q - r, r * 2, r * 2));
		}
		Fx.glow(g, x, y, 44 * s, palette.mid(), palette.mid(), 0.25 * a);
	}

}
