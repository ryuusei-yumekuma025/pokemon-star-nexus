package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #133
public class AmnesiaEffect extends ImpactEffect {

	public AmnesiaEffect() {
		super(EffectPalette.PSYCHIC, 200, 1100);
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
		for (int arm = 0; arm < 2; arm++) {
			Path2D.Double sp = new Path2D.Double();
			for (int i = 0; i <= 34; i++) {
				double q = i / 34.0;
				double ang = q * Math.PI * 3 - p * 7 + arm * Math.PI;
				double r = (6 + 38 * q) * s * (1 - 0.35 * p);
				double px = ox + Math.cos(ang) * r;
				double py = oy - 6 * s + Math.sin(ang) * r * 0.8;
				if (i == 0) {
					sp.moveTo(px, py);
				} else {
					sp.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.8 * a));
			g.draw(sp);
		}
		Random rnd = new Random(133);
		for (int i = 0; i < 9; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double px = ox + (rnd.nextDouble() - 0.5) * 46 * s;
			double py = oy - 10 * s - 54 * s * q;
			Fx.glow(g, px, py, 5 * s, palette.core(), palette.bright(), 0.9 * Math.sin(Math.PI * q));
		}
		Fx.glow(g, ox, oy - 6 * s, 24 * s, palette.core(), palette.mid(), 0.35 * a);
	}

}
