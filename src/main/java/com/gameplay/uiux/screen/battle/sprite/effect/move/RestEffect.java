package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #156
public class RestEffect extends ImpactEffect {

	public RestEffect() {
		super(EffectPalette.ICE, 200, 1300);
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
		Fx.glow(g, ox, oy, 56 * s, palette.mid(), palette.mid(), 0.38 * a);
		Fx.ring(g, ox, oy + 24 * s, 40 * s, 3 * s, palette.bright(), 0.7 * a, 0.3);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp((p * 1.6 - k * 0.22));
			if (q <= 0 || q >= 1) {
				continue;
			}
			double zx = ox + 14 * s + k * 14 * s + Math.sin(q * 5) * 3 * s;
			double zy = oy - 20 * s - 46 * s * q - k * 4 * s;
			double u = (6 + 3 * k) * s;
			double za = Math.sin(Math.PI * q);
			g.setStroke(new BasicStroke((float) (2.6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.core(), za));
			Path2D.Double zz = new Path2D.Double();
			zz.moveTo(zx - u, zy - u);
			zz.lineTo(zx + u, zy - u);
			zz.lineTo(zx - u, zy + u);
			zz.lineTo(zx + u, zy + u);
			g.draw(zz);
		}
		Random rnd = new Random(156);
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Fx.star(g, ox + (rnd.nextDouble() - 0.5) * 70 * s, oy - 20 * s - 30 * s * q, 3 * s, 4, palette.core(), palette.bright(), Math.sin(Math.PI * q));
		}
	}

}
