package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #157
public class RockSlideEffect extends ImpactEffect {

	public RockSlideEffect() {
		super(EffectPalette.ROCK, 200, 1000);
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
		double a = 1 - Fx.clamp((p - 0.7) / 0.3);
		Random rnd = new Random(157);
		for (int i = 0; i < 8; i++) {
			double start = rnd.nextDouble() * 0.4;
			double q = Fx.clamp((p - start) / 0.25);
			double bx = x + (rnd.nextDouble() - 0.5) * 70 * s;
			double land = y + (rnd.nextDouble() - 0.3) * 16 * s;
			double by = land - 110 * s * (1 - Fx.ease(q));
			double r = (7 + rnd.nextDouble() * 7) * s;
			if (q > 0) {
				Path2D.Double rock = new Path2D.Double();
				for (int k = 0; k < 6; k++) {
					double ang = Math.PI * 2 * k / 6 + i;
					double rr = r * (0.75 + 0.35 * ((k * 7 + i) % 3) / 2.0);
					double px = bx + Math.cos(ang) * rr;
					double py = by + Math.sin(ang) * rr * 0.85;
					if (k == 0) {
						rock.moveTo(px, py);
					} else {
						rock.lineTo(px, py);
					}
				}
				rock.closePath();
				g.setColor(Fx.alpha(palette.mid(), a));
				g.fill(rock);
				g.setStroke(new BasicStroke((float) (1.8 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.setColor(Fx.alpha(palette.bright(), a));
				g.draw(rock);
				if (q >= 1) {
					double d = Fx.clamp((p - start - 0.25) / 0.3);
					Fx.ring(g, bx, land + 4 * s, r * 2.4 * Fx.ease(d), 2 * s * (1 - d) + 0.8, palette.core(), 0.7 * (1 - d), 0.35);
				}
			}
		}
		Fx.glow(g, x, y + 10 * s, 50 * s, palette.mid(), palette.mid(), 0.2 * Math.sin(Math.PI * p));
	}

}
