package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #100
public class TeleportEffect extends ImpactEffect {

	public TeleportEffect() {
		super(EffectPalette.PSYCHIC, 200, 1000);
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
		if (index != 0) {
			return;
		}
		double ox = scene.origin().getX();
		double oy = scene.origin().getY();

		double a = Math.sin(Math.PI * Math.min(1, p));
		double in = Fx.ease(Math.min(1, p * 2));
		double w = 26 * s * (1 - in * 0.8);
		double h = 52 * s * (0.4 + 0.6 * in);
		g.setPaint(new GradientPaint(0, (float) (oy - h), Fx.alpha(palette.core(), 0), 0, (float) oy, Fx.alpha(palette.bright(), 0.85 * a)));
		g.fill(new Rectangle2D.Double(ox - w, oy - h, w * 2, h * 2));
		g.setPaint(new GradientPaint(0, (float) oy, Fx.alpha(palette.bright(), 0.85 * a), 0, (float) (oy + h), Fx.alpha(palette.core(), 0)));
		g.fill(new Rectangle2D.Double(ox - w, oy, w * 2, h));
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.15);
			Fx.ring(g, ox, oy, 8 * s + 52 * s * Fx.ease(q), 3 * s * (1 - q) + 1, palette.bright(), 0.9 * (1 - q), 0.5);
		}
		Random rnd = new Random(100);
		for (int i = 0; i < 14; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double ang = rnd.nextDouble() * Math.PI * 2;
			double d = (50 - 44 * Fx.ease(q)) * s;
			Fx.star(g, ox + Math.cos(ang) * d, oy + Math.sin(ang) * d * 0.9, 3.4 * s, 4, Color.WHITE, palette.bright(), Math.sin(Math.PI * q));
		}
		Fx.glow(g, ox, oy, 30 * s * (1 - 0.5 * in), Color.WHITE, palette.mid(), 0.7 * a);
	}

}
