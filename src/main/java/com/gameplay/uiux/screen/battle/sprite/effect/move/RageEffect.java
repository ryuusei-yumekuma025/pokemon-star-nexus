package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #99
public class RageEffect extends ImpactEffect {

	public RageEffect() {
		super(EffectPalette.FIRE, 200, 1200);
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
		double pulse = 0.6 + 0.4 * Math.sin(p * 26);
		Fx.glow(g, ox, oy, 62 * s * (0.6 + 0.4 * pulse), palette.core(), palette.mid(), 0.55 * a);
		for (int i = 0; i < 9; i++) {
			double ang = Math.PI * 2 * i / 9;
			double fh = (16 + 10 * Math.sin(p * 18 + i * 1.7)) * s;
			double bx = ox + Math.cos(ang) * 34 * s;
			double by = oy + 20 * s + Math.sin(ang) * 8 * s;
			Path2D.Double fl = new Path2D.Double();
			fl.moveTo(bx - 4 * s, by);
			fl.quadTo(bx - 4 * s, by - fh * 0.5, bx, by - fh);
			fl.quadTo(bx + 4 * s, by - fh * 0.5, bx + 4 * s, by);
			fl.closePath();
			g.setColor(Fx.alpha(palette.mid(), 0.85 * a));
			g.fill(fl);
		}
		double bx = ox + 22 * s;
		double by = oy - 34 * s;
		double sc = 1 + 0.2 * Math.sin(p * 30);
		g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(EffectPalette.FIRE.bright(), 0.95 * a));
		for (int k = 0; k < 4; k++) {
			double ang = Math.PI / 4 + k * Math.PI / 2;
			double rr = 7 * s * sc;
			double cx = bx + Math.cos(ang) * rr;
			double cy = by + Math.sin(ang) * rr;
			g.draw(new Arc2D.Double(cx - 4 * s * sc, cy - 4 * s * sc, 8 * s * sc, 8 * s * sc, Math.toDegrees(ang) + 180, 270, Arc2D.OPEN));
		}
		Fx.ring(g, ox, oy + 20 * s, 12 * s + 40 * s * ((p * 2.2) % 1), 3 * s, palette.bright(), 0.6 * a, 0.3);
	}

}
