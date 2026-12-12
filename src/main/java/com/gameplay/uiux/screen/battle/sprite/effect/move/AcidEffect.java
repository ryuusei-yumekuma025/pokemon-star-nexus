package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #51
public class AcidEffect extends ImpactEffect {

	public AcidEffect() {
		super(EffectPalette.POISON, 420, 1000);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		for (int k = 0; k < 5; k++) {
			double q = Fx.clamp(f * 1.3 - k * 0.09);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Point2D pt = Fx.arcPoint(o, new Point2D.Double(x, y), Fx.ease(q), 0.4);
			g.setColor(Fx.alpha(palette.mid(), 0.95));
			g.fill(new Ellipse2D.Double(pt.getX() - 4 * s, pt.getY() - 5 * s, 8 * s, 10 * s));
			g.setColor(Fx.alpha(palette.core(), 0.8));
			g.fill(new Ellipse2D.Double(pt.getX() - 1.5 * s, pt.getY() - 3 * s, 3 * s, 3 * s));
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.6) / 0.4);
		double e = Fx.ease(Math.min(1, p * 3));
		g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y + 8 * s), (float) (32 * s * e + 1), new float[]{0f, 1f}, new Color[]{Fx.alpha(palette.mid(), 0.85 * a), Fx.alpha(palette.mid(), 0)}));
		g.fill(new Ellipse2D.Double(x - 32 * s * e, y - 6 * s * e, 64 * s * e, 28 * s * e));
		Random rnd = new Random(51);
		for (int i = 0; i < 9; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.5) / 0.5);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double bx = x + (rnd.nextDouble() - 0.5) * 50 * s;
			double by = y + 8 * s - 30 * s * q;
			double r = (2.5 + rnd.nextDouble() * 4) * s;
			g.setStroke(new BasicStroke((float) (1.4 * s)));
			g.setColor(Fx.alpha(palette.core(), 0.9 * Math.sin(Math.PI * q)));
			g.draw(new Ellipse2D.Double(bx - r, by - r, r * 2, r * 2));
		}
		for (int i = 0; i < 6; i++) {
			double dx = (rnd.nextDouble() - 0.5) * 40 * s;
			double q = Fx.clamp((p - 0.2 - rnd.nextDouble() * 0.3) / 0.5);
			g.setColor(Fx.alpha(palette.bright(), 0.9 * (1 - q) * Math.min(1, p * 5)));
			g.fill(new RoundRectangle2D.Double(x + dx - 1.6 * s, y - 14 * s + q * 30 * s, 3.2 * s, 8 * s, 3 * s, 3 * s));
		}
		Fx.ring(g, x, y + 8 * s, 40 * s * Fx.ease(p), 2.4 * s * (1 - p) + 1, palette.core(), 0.7 * a, 0.4);
	}

}
