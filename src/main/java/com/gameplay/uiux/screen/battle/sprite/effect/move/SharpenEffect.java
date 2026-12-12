package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #159
public class SharpenEffect extends ImpactEffect {

	public SharpenEffect() {
		super(EffectPalette.STEEL, 200, 900);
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
		Fx.glow(g, ox, oy, 40 * s, palette.core(), palette.mid(), 0.3 * a);
		for (int k = 0; k < 3; k++) {
			double q = Fx.clamp(p * 1.7 - k * 0.2);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double gx = ox - 40 * s + 80 * s * q;
			Fx.streak(g, gx - 14 * s, oy + 32 * s, gx + 14 * s, oy - 32 * s, (6 - k) * s, palette, 0.9 * Math.sin(Math.PI * q));
		}
		Random rnd = new Random(159);
		for (int i = 0; i < 5; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.5) / 0.4);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double sx = ox + (rnd.nextDouble() - 0.5) * 56 * s;
			double sy = oy + (rnd.nextDouble() - 0.5) * 50 * s;
			double u = 9 * s * Math.sin(Math.PI * q);
			g.setStroke(new BasicStroke((float) (1.8 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(Color.WHITE, 0.95));
			g.draw(new Line2D.Double(sx - u, sy, sx + u, sy));
			g.draw(new Line2D.Double(sx, sy - u * 1.3, sx, sy + u * 1.3));
			Fx.glow(g, sx, sy, 5 * s, Color.WHITE, palette.bright(), 0.8 * Math.sin(Math.PI * q));
		}
	}

}
