package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #111
public class DefenseCurlEffect extends ImpactEffect {

	public DefenseCurlEffect() {
		super(EffectPalette.GROUND, 200, 900);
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
		double spin = p * 10;
		for (int arm = 0; arm < 3; arm++) {
			Path2D.Double sp = new Path2D.Double();
			for (int i = 0; i <= 26; i++) {
				double q = i / 26.0;
				double ang = spin + arm * Math.PI * 2 / 3 + q * 2.6;
				double r = (46 - 30 * Fx.ease(Math.min(1, p * 1.6))) * s * (1 - q * 0.5);
				double px = ox + Math.cos(ang) * r;
				double py = oy + Math.sin(ang) * r * 0.9;
				if (i == 0) {
					sp.moveTo(px, py);
				} else {
					sp.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.mid(), 0.7 * a));
			g.draw(sp);
			g.setStroke(new BasicStroke((float) (1.6 * s)));
			g.setColor(Fx.alpha(palette.core(), 0.95 * a));
			g.draw(sp);
		}
		Fx.ring(g, ox, oy + 24 * s, 40 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.bright(), 0.7 * (1 - p), 0.3);
		Fx.sparks(g, ox, oy + 24 * s, 8, 111, p, 30 * s, 10 * s, 2 * s, palette.bright());
	}

}
