package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #104
public class DoubleTeamEffect extends ImpactEffect {

	public DoubleTeamEffect() {
		super(EffectPalette.SILVER, 200, 900);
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
		double sway = Math.sin(p * 9) * 6 * s;
		for (int k = -2; k <= 2; k++) {
			if (k == 0) {
				continue;
			}
			double cx = ox + k * 24 * s * Fx.ease(Math.min(1, p * 2.5)) + sway * k * 0.4;
			g.setColor(Fx.alpha(palette.bright(), 0.28 * a));
			g.fill(new Ellipse2D.Double(cx - 13 * s, oy - 28 * s, 26 * s, 50 * s));
			g.setStroke(new BasicStroke((float) (1.6 * s)));
			g.setColor(Fx.alpha(palette.core(), 0.7 * a));
			g.draw(new Ellipse2D.Double(cx - 13 * s, oy - 28 * s, 26 * s, 50 * s));
		}
		Fx.glow(g, ox, oy, 40 * s, palette.core(), palette.mid(), 0.3 * a);
	}

}
