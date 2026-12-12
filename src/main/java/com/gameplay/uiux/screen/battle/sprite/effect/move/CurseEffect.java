package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #174
public class CurseEffect extends ImpactEffect {

	public CurseEffect() {
		super(EffectPalette.GHOST, 200, 1300);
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
		double e = Fx.ease(Math.min(1, p * 2));
		Fx.glow(g, ox, oy + 6 * s, 56 * s * e, EffectPalette.DARK.mid(), EffectPalette.DARK.bright(), 0.5 * a);
		double spin = p * 3;
		double r = 40 * s * e;
		g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.9 * a));
		g.draw(new Ellipse2D.Double(ox - r, oy + 20 * s - r * 0.35, r * 2, r * 0.7));
		for (int i = 0; i < 6; i++) {
			double ang = spin + Math.PI * 2 * i / 6;
			double rx = ox + Math.cos(ang) * r;
			double ry = oy + 20 * s + Math.sin(ang) * r * 0.35;
			g.setColor(Fx.alpha(palette.core(), 0.9 * a));
			g.draw(new Line2D.Double(rx, ry - 5 * s, rx, ry + 5 * s));
			g.draw(new Line2D.Double(rx - 3 * s, ry - 2 * s, rx + 3 * s, ry + 2 * s));
		}
		double nail = Fx.ease(Math.min(1, p * 3));
		double drop = 30 * s * (1 - nail);
		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.core(), 0.95 * a));
		g.draw(new Line2D.Double(ox, oy - 56 * s - drop, ox, oy - 14 * s - drop));
		g.draw(new Line2D.Double(ox - 7 * s, oy - 56 * s - drop, ox + 7 * s, oy - 56 * s - drop));
		Fx.glow(g, ox, oy - 14 * s - drop, 8 * s, palette.core(), palette.mid(), 0.8 * a);
		Random rnd = new Random(174);
		for (int i = 0; i < 6; i++) {
			double q = Fx.clamp((p - rnd.nextDouble() * 0.4) / 0.6);
			if (q <= 0 || q >= 1) {
				continue;
			}
			Fx.glow(g, ox + (rnd.nextDouble() - 0.5) * 50 * s, oy + 14 * s - 60 * s * q, 5 * s, palette.bright(), palette.mid(), 0.8 * Math.sin(Math.PI * q));
		}
	}

}
