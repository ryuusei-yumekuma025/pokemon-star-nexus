package com.gameplay.uiux.screen.battle.sprite.effect;

import java.awt.geom.Point2D;
import java.util.List;

public record EffectScene(Point2D origin, List<Point2D> targets, double scale, long launchMs) {
}