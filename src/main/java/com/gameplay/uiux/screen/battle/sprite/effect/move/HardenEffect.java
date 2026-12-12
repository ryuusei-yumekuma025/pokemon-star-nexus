package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #106
public class HardenEffect extends ImpactEffect {

	public HardenEffect() {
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
		double e = Fx.ease(Math.min(1, p * 2));
		double r = (58 - 24 * e) * s;
		Path2D.Double hex = new Path2D.Double();
		for (int i = 0; i < 6; i++) {
			double ang = Math.PI / 3 * i + Math.PI / 6;
			double px = ox + Math.cos(ang) * r;
			double py = oy + Math.sin(ang) * r * 1.1;
			if (i == 0) {
				hex.moveTo(px, py);
			} else {
				hex.lineTo(px, py);
			}
		}
		hex.closePath();
		g.setColor(Fx.alpha(palette.mid(), 0.28 * a));
		g.fill(hex);
		g.setStroke(new BasicStroke((float) (4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), 0.95 * a));
		g.draw(hex);
		g.setStroke(new BasicStroke((float) (1.4 * s)));
		g.setColor(Fx.alpha(palette.core(), a));
		g.draw(hex);
		double glint = Fx.clamp((p - 0.35) / 0.4);
		if (glint > 0 && glint < 1) {
			double gx = ox - r + 2 * r * glint;
			Fx.streak(g, gx - 10 * s, oy + 30 * s, gx + 10 * s, oy - 30 * s, 5 * s, palette, 0.9 * Math.sin(Math.PI * glint));
		}
	}

}
