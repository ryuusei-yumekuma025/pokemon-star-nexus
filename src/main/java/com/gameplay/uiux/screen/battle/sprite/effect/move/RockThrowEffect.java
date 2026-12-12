package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #88
public class RockThrowEffect extends ImpactEffect {

	public RockThrowEffect() {
		super(EffectPalette.ROCK, 450, 850);
	}

	@Override
	protected void paintFlight(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double f = flight(t);
		double x = target.getX();
		double y = target.getY();
		Point2D o = scene.origin();
		Point2D pt = Fx.arcPoint(o, new Point2D.Double(x, y), Fx.ease(f), 0.45);
		AffineTransform old = g.getTransform();
		g.translate(pt.getX(), pt.getY());
		g.rotate(f * 14);
		Path2D.Double rock = new Path2D.Double();
		for (int k = 0; k < 7; k++) {
			double ra = Math.PI * 2 * k / 7;
			double rr = (11 + (k % 3) * 3) * s;
			if (k == 0) {
				rock.moveTo(Math.cos(ra) * rr, Math.sin(ra) * rr);
			} else {
				rock.lineTo(Math.cos(ra) * rr, Math.sin(ra) * rr);
			}
		}
		rock.closePath();
		g.setColor(Fx.alpha(palette.mid(), 1));
		g.fill(rock);
		g.setStroke(new BasicStroke((float) (2 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 1));
		g.draw(rock);
		g.setTransform(old);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - Fx.clamp((p - 0.5) / 0.5);
		double e = Fx.ease(Math.min(1, p * 3));
		Fx.glow(g, x, y, 36 * s * e, palette.bright(), palette.mid(), 0.45 * Math.max(0, 1 - p * 1.6));
		Random rnd = new Random(88);
		for (int i = 0; i < 9; i++) {
			double ang = Math.PI * 2 * i / 9 + rnd.nextDouble() * 0.5;
			double sp = (20 + rnd.nextDouble() * 38) * s;
			double r = (3 + rnd.nextDouble() * 4) * s;
			double px = x + Math.cos(ang) * sp * Fx.ease(p);
			double py = y + Math.sin(ang) * sp * 0.8 * Fx.ease(p) + 34 * s * p * p;
			Path2D.Double rock = new Path2D.Double();
			for (int k = 0; k < 5; k++) {
				double ra = Math.PI * 2 * k / 5 + i + p * 6;
				double rr = r * (0.7 + 0.5 * ((k * 5 + i) % 3) / 2.0);
				double qx = px + Math.cos(ra) * rr;
				double qy = py + Math.sin(ra) * rr;
				if (k == 0) {
					rock.moveTo(qx, qy);
				} else {
					rock.lineTo(qx, qy);
				}
			}
			rock.closePath();
			g.setColor(Fx.alpha(palette.mid(), a));
			g.fill(rock);
			g.setStroke(new BasicStroke((float) (1.2 * s)));
			g.setColor(Fx.alpha(palette.bright(), a));
			g.draw(rock);
		}
		Fx.ring(g, x, y + 8 * s, 40 * s * Fx.ease(p), 3 * s * (1 - p) + 1, palette.bright(), 0.8 * a, 0.4);
	}

}
