package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #95
public class HypnosisEffect extends ImpactEffect {

	public HypnosisEffect() {
		super(EffectPalette.PSYCHIC, 350, 1400);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		Fx.glow(g, pt.getX(), pt.getY(), 8 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.03));
		double spin = p * 10;
		double R = 40 * s * Fx.ease(Math.min(1, p * 2));
		Path2D.Double sp = new Path2D.Double();
		for (int i = 0; i <= 60; i++) {
			double q = i / 60.0;
			double ang = spin + q * Math.PI * 6;
			double r = R * q;
			double px = x + Math.cos(ang) * r;
			double py = y + Math.sin(ang) * r * 0.85;
			if (i == 0) {
				sp.moveTo(px, py);
			} else {
				sp.lineTo(px, py);
			}
		}
		g.setStroke(new BasicStroke((float) (5 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.mid(), 0.6 * a));
		g.draw(sp);
		g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(Color.WHITE, 0.95 * a));
		g.draw(sp);
		Fx.glow(g, x, y, 14 * s, Color.WHITE, palette.bright(), 0.7 * a);
		double sw = 14 * s * Math.sin(p * 9);
		Fx.glow(g, x + sw * 3, y - 40 * s, 4 * s, Color.WHITE, palette.bright(), 0.6 * a);
		for (int i = 0; i < 4; i++) {
			double q = Fx.clamp((p - 0.3 - i * 0.12) / 0.4);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Fx.star(g, x + (i - 1.5) * 16 * s, y - 36 * s - 20 * s * q, 4 * s, 4, palette.core(), palette.bright(), Math.sin(Math.PI * q));
		}
	}

}
