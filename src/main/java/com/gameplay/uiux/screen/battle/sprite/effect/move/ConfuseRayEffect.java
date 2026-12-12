package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #109
public class ConfuseRayEffect extends ImpactEffect {

	public ConfuseRayEffect() {
		super(EffectPalette.GHOST, 420, 900);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		double wob = Math.sin(f * 20) * 9 * s;
		for (int k = 0; k < 3; k++) {
			double q = Math.max(0, f - k * 0.06);
			Point2D pk = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(q));
			Fx.glow(g, pk.getX(), pk.getY() + wob * (1 - k * 0.3), (10 - k * 2) * s, palette.core(), palette.mid(), 0.8 - k * 0.2);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p));
		Fx.glow(g, x, y, 44 * s, palette.mid(), palette.mid(), 0.4 * a);
		for (int arm = 0; arm < 2; arm++) {
			Path2D.Double sp = new Path2D.Double();
			for (int i = 0; i <= 30; i++) {
				double q = i / 30.0;
				double ang = q * Math.PI * 3.2 + arm * Math.PI + p * 8;
				double r = (4 + 34 * q) * s;
				double px = x + Math.cos(ang) * r;
				double py = y + Math.sin(ang) * r * 0.75;
				if (i == 0) {
					sp.moveTo(px, py);
				} else {
					sp.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(palette.bright(), 0.85 * a));
			g.draw(sp);
		}
		for (int i = 0; i < 3; i++) {
			double ang = p * 6 + i * 2.1;
			Fx.star(g, x + Math.cos(ang) * 30 * s, y - 24 * s + Math.sin(ang) * 8 * s, 6 * s, 5, palette.core(), palette.bright(), a);
		}
	}

}
