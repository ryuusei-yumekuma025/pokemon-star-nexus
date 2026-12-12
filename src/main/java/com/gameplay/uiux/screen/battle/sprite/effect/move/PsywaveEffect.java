package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #149
public class PsywaveEffect extends ImpactEffect {

	public PsywaveEffect() {
		super(EffectPalette.PSYCHIC, 420, 900);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Path2D.Double wave = new Path2D.Double();
		double len = Math.hypot(x - o.getX(), y - o.getY());
		double ang = Math.atan2(y - o.getY(), x - o.getX());
		int n = 28;
		for (int i = 0; i <= n; i++) {
			double q = i / (double) n;
			double d = len * f * q;
			double off = Math.sin(q * 12 - f * 14) * 8 * s * q;
			double px = o.getX() + Math.cos(ang) * d - Math.sin(ang) * off;
			double py = o.getY() + Math.sin(ang) * d + Math.cos(ang) * off;
			if (i == 0) {
				wave.moveTo(px, py);
			} else {
				wave.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.6));
		g.draw(wave);
		g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 0.95));
		g.draw(wave);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		Color[] band = {palette.mid(), palette.bright(), palette.core()};
		for (int k = 0; k < 5; k++) {
			double q = Fx.clamp(p * 1.6 - k * 0.1);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double r = 10 * s + 52 * s * Fx.ease(q);
			g.setStroke(new BasicStroke((float) (4 * s * (1 - q) + 1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(band[k % 3], 0.9 * (1 - q)));
			g.draw(new Ellipse2D.Double(x - r, y - r * 0.8, r * 2, r * 1.6));
		}
		Fx.glow(g, x, y, 34 * s, palette.core(), palette.mid(), 0.45 * a);
	}

}
