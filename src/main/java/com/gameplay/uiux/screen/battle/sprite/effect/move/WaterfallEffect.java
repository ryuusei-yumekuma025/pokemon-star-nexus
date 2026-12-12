package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #127
public class WaterfallEffect extends ImpactEffect {

	public WaterfallEffect() {
		super(EffectPalette.WATER, 200, 950);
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
		return;
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double fall = Fx.ease(Math.min(1, p * 3));
		double a = 1 - Fx.clamp((p - 0.55) / 0.45);
		double top = y - 110 * s;
		double by = top + (y - top) * fall;
		for (int i = -2; i <= 2; i++) {
			double bx = x + i * 8 * s;
			double w = (6 - Math.abs(i)) * s;
			g.setPaint(new GradientPaint((float) bx, (float) top, Fx.alpha(palette.mid(), 0), (float) bx, (float) by, Fx.alpha(palette.bright(), 0.9 * a)));
			g.fill(new RoundRectangle2D.Double(bx - w, top, w * 2, by - top, w, w));
		}
		if (fall > 0.9) {
			double q = Fx.clamp((p - 0.3) / 0.7);
			Fx.ring(g, x, y + 8 * s, 14 * s + 54 * s * Fx.ease(q), 4 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.35);
			Random rnd = new Random(127);
			for (int i = 0; i < 12; i++) {
				double ang = Math.PI * (1 + rnd.nextDouble());
				double sp = (16 + rnd.nextDouble() * 30) * s;
				double dx = Math.cos(ang) * sp * q;
				double dy = Math.sin(ang) * sp * q * 1.4 + 30 * s * q * q;
				g.setColor(Fx.alpha(palette.core(), 0.9 * (1 - q)));
				g.fill(new Ellipse2D.Double(x + dx - 2.4 * s, y + 8 * s + dy - 2.4 * s, 4.8 * s, 4.8 * s));
			}
		}
	}

}
