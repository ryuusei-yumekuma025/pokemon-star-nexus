package com.gameplay.uiux.screen.battle.sprite.effect.move;

import com.gameplay.uiux.screen.battle.sprite.effect.EffectScene;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.EffectPalette;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.Fx;
import com.gameplay.uiux.screen.battle.sprite.effect.archetype.ImpactEffect;

import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

//	Hiệu ứng riêng của chiêu #45
public class GrowlEffect extends ImpactEffect {

	public GrowlEffect() {
		super(EffectPalette.NORMAL, 320, 780);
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
		for (int k = 0; k < 3; k++) {
			double pk = f - k * 0.18;
			if (pk <= 0 || pk >= 1) {
				continue;
			}
			Point2D pos = Fx.lerp(o, target, pk);
			spiky(g, pos.getX(), pos.getY(), (10 + 14 * pk) * s, 5 * s, 10, Math.sin(Math.PI * pk), s);
		}
	}

	@Override
	protected void paintImpact(Graphics2D g, EffectScene scene, Point2D target, int index, long t) {
		double s = scene.scale();
		double p = progress(t);
		double x = target.getX();
		double y = target.getY();
		double a = 1 - p;
		for (int k = 0; k < 2; k++) {
			double u = Fx.clamp(p * 1.4 - k * 0.25);
			spiky(g, x, y, 50 * s * Fx.ease(u), 8 * s, 14, 0.8 * (1 - u), s);
		}
		for (int k = 0; k < 3; k++) {
			double u = Fx.clamp(p * 1.3 - k * 0.2);
			double ay = y - 30 * s + u * 46 * s;
			double ax = x + (k - 1) * 18 * s;
			double al = Math.sin(Math.PI * u);
			g.setStroke(new BasicStroke((float) (3 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.setColor(Fx.alpha(new Color(110, 170, 255), al));
			g.draw(new Line2D.Double(ax - 7 * s, ay - 5 * s, ax, ay));
			g.draw(new Line2D.Double(ax + 7 * s, ay - 5 * s, ax, ay));
		}
	}


	//	Vòng gai (sóng gầm gừ)
	private void spiky(Graphics2D g, double x, double y, double r, double spike, int teeth, double a, double s) {
		if (r < 1 || a <= 0) {
			return;
		}
		Path2D.Double path = new Path2D.Double();
		int n = teeth * 2;
		for (int i = 0; i < n; i++) {
			double ang = Math.PI * 2 * i / n;
			double rad = (i % 2 == 0) ? r + spike : r;
			double px = x + Math.cos(ang) * rad;
			double py = y + Math.sin(ang) * rad * 0.6;
			if (i == 0) {
				path.moveTo(px, py);
			} else {
				path.lineTo(px, py);
			}
		}
		path.closePath();
		g.setStroke(new BasicStroke((float) (2.4 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.setColor(Fx.alpha(palette.bright(), a));
		g.draw(path);
	}

}
