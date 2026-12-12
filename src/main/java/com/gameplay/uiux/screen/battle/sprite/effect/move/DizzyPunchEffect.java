package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #146
public class DizzyPunchEffect extends ImpactEffect {

	public DizzyPunchEffect() {
		super(EffectPalette.PSYCHIC, 150, 900);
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
		double e = Fx.ease(Math.min(1, p / 0.2));
		if (p < 0.45) {
			Fx.fist(g, x + (1 - e) * 44 * s, y - (1 - e) * 20 * s, 1.3 * s, palette, 1 - Math.max(0, (p - 0.3) / 0.15), -0.4);
		}
		if (p > 0.17) {
			double q = (p - 0.17) / 0.83;
			Fx.star(g, x, y, 30 * s * (0.5 + 0.6 * Fx.ease(Math.min(1, q * 2))), 9, palette.mid(), palette.bright(), 1 - Fx.clamp(q * 1.5));
			double sa = Math.sin(Math.PI * Fx.clamp(q * 1.1));
			for (int i = 0; i < 4; i++) {
				double ang = q * 9 + i * Math.PI / 2;
				Fx.star(g, x + Math.cos(ang) * 28 * s, y - 40 * s + Math.sin(ang) * 8 * s, 6 * s, 5, palette.core(), palette.bright(), sa);
			}
			g.setStroke(new BasicStroke((float) (1.6 * s)));
			g.setColor(Fx.alpha(palette.bright(), 0.5 * sa));
			g.draw(new Ellipse2D.Double(x - 28 * s, y - 48 * s, 56 * s, 16 * s));
		}
	}

}
