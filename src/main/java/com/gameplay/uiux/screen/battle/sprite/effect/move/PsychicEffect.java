package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #94
public class PsychicEffect extends ImpactEffect {

	public PsychicEffect() {
		super(EffectPalette.PSYCHIC, 450, 1300);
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
		Point2D pt = Fx.lerp(o, new Point2D.Double(x, y), Fx.ease(f));
		for (int k = 0; k < 3; k++) {
			double r = (10 + k * 8) * s;
			g.setStroke(new BasicStroke((float) (2.4 * s)));
			g.setColor(Fx.alpha(palette.bright(), 0.8 - k * 0.2));
			g.draw(new Ellipse2D.Double(pt.getX() - r, pt.getY() - r, r * 2, r * 2));
		}
		Fx.glow(g, pt.getX(), pt.getY(), 20 * s, palette.core(), palette.mid(), 0.7);
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = Math.sin(Math.PI * Math.min(1, p * 1.03));
		double squeeze = Fx.ease(Math.min(1, p * 1.8));
		for (int k = 0; k < 4; k++) {
			double r = (74 - 48 * squeeze) * s - k * 9 * s;
			if (r < 4 * s) {
				continue;
			}
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(k % 2 == 0 ? palette.bright() : palette.mid(), 0.85 * a));
			g.draw(new Ellipse2D.Double(x - r, y - r, r * 2, r * 2));
		}
		g.setStroke(new BasicStroke((float) (1.2 * s)));
		g.setColor(Fx.alpha(palette.core(), 0.6 * a));
		for (int i = 0; i < 8; i++) {
			double ang = Math.PI * 2 * i / 8 + p * 2;
			double r0 = (74 - 48 * squeeze) * s;
			g.draw(new Line2D.Double(x + Math.cos(ang) * r0, y + Math.sin(ang) * r0, x + Math.cos(ang) * r0 * 0.3, y + Math.sin(ang) * r0 * 0.3));
		}
		Fx.glow(g, x, y, 56 * s * (0.4 + squeeze), palette.core(), palette.mid(), 0.5 * a);
		double burst = Fx.clamp((p - 0.6) / 0.4);
		if (burst > 0) {
			Fx.star(g, x, y, 40 * s * Fx.ease(burst), 10, Color.WHITE, palette.bright(), 1 - burst);
			Fx.ring(g, x, y, 20 * s + 60 * s * burst, 5 * s * (1 - burst) + 1, palette.core(), 0.9 * (1 - burst), 1);
		}
	}

}
