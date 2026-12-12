package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #93
public class ConfusionEffect extends ImpactEffect {

	public ConfusionEffect() {
		super(EffectPalette.PSYCHIC, 350, 1100);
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
		for (int i = 0; i < 2; i++) {
			double ang = f * 18 + i * Math.PI;
			Fx.glow(g, pt.getX() + Math.cos(ang) * 8 * s, pt.getY() + Math.sin(ang) * 8 * s, 4 * s, palette.core(), palette.bright(), 0.8);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.05));
		for (int k = 0; k < 4; k++) {
			double q = Fx.clamp(p * 1.4 - k * 0.12);
			if (q <= 0 || q >= 1) {
				continue;
			}
			double r = 8 * s + 44 * s * Fx.ease(q);
			Path2D.Double rp = new Path2D.Double();
			for (int i = 0; i <= 36; i++) {
				double ang = Math.PI * 2 * i / 36;
				double rr = r + Math.sin(ang * 5 + p * 14) * 3 * s;
				double px = x + Math.cos(ang) * rr;
				double py = y + Math.sin(ang) * rr * 0.8;
				if (i == 0) {
					rp.moveTo(px, py);
				} else {
					rp.lineTo(px, py);
				}
			}
			g.setStroke(new BasicStroke((float) (3 * s * (1 - q) + 1), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(k % 2 == 0 ? palette.bright() : palette.mid(), 0.9 * (1 - q)));
			g.draw(rp);
		}
		for (int i = 0; i < 3; i++) {
			double ang = p * 7 + i * Math.PI * 2 / 3;
			Fx.star(g, x + Math.cos(ang) * 26 * s, y - 22 * s + Math.sin(ang) * 7 * s, 5 * s, 5, palette.core(), palette.bright(), a);
		}
		Fx.glow(g, x, y, 36 * s, palette.core(), palette.mid(), 0.35 * a);
	}

}
