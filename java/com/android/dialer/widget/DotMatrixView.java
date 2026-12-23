/* Copyright (C) 2026 Yugen AOSP. Apache-2.0 */
package com.android.dialer.widget;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

/** Animated ring around the avatar. Styles: 0 dots, 1 rings, 2 wave, 3 orbit, 4 none. */
public class DotMatrixView extends View {
  private static final int GRID = 21;
  private static final float INNER = 4f;
  private static final float OUTER = 10f;
  private static final long PERIOD_MS = 2400;

  private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
  private ValueAnimator animator;
  private float phase;
  private boolean active = true;
  private int style = 0;

  public DotMatrixView(Context c) { this(c, null); }

  public DotMatrixView(Context c, AttributeSet a) {
    super(c, a);
    paint.setColor(Color.WHITE);
  }

  public void setStyle(int style, int color) {
    this.style = style;
    paint.setColor(color);
    setVisibility(style == 4 ? INVISIBLE : VISIBLE);
    invalidate();
  }

  public void setActive(boolean on) {
    active = on;
    if (on) { start(); } else { stop(); phase = 0f; invalidate(); }
  }

  @Override protected void onAttachedToWindow() { super.onAttachedToWindow(); if (active) { start(); } }
  @Override protected void onDetachedFromWindow() { stop(); super.onDetachedFromWindow(); }

  private void start() {
    if (animator != null) { return; }
    animator = ValueAnimator.ofFloat(0f, 1f);
    animator.setDuration(PERIOD_MS);
    animator.setRepeatCount(ValueAnimator.INFINITE);
    animator.setInterpolator(new LinearInterpolator());
    animator.addUpdateListener(a -> { phase = (float) a.getAnimatedValue(); invalidate(); });
    animator.start();
  }

  private void stop() { if (animator != null) { animator.cancel(); animator = null; } }

  @Override protected void onMeasure(int w, int h) {
    int size = Math.min(MeasureSpec.getSize(w), MeasureSpec.getSize(h));
    if (MeasureSpec.getMode(w) == MeasureSpec.UNSPECIFIED) { size = MeasureSpec.getSize(h); }
    setMeasuredDimension(resolveSize(size, w), resolveSize(size, h));
  }

  @Override protected void onDraw(Canvas canvas) {
    float s = Math.min(getWidth(), getHeight());
    float cx = getWidth() / 2f, cy = getHeight() / 2f;
    switch (style) {
      case 1: drawRings(canvas, cx, cy, s); break;
      case 2: drawWave(canvas, cx, cy, s); break;
      case 3: drawOrbit(canvas, cx, cy, s); break;
      case 4: break;
      default: drawDots(canvas, cx, cy, s);
    }
  }

  private void drawDots(Canvas canvas, float cx, float cy, float s) {
    float cell = s / GRID, maxR = cell * 0.42f;
    int mid = GRID / 2;
    paint.setStyle(Paint.Style.FILL);
    for (int gy = 0; gy < GRID; gy++) {
      for (int gx = 0; gx < GRID; gx++) {
        int dx = gx - mid, dy = gy - mid;
        float d = Math.max(Math.abs(dx), Math.abs(dy));
        if (d < INNER || d > OUTER || Math.abs(dx) + Math.abs(dy) > OUTER * 1.55f) { continue; }
        float t = phase - (d - INNER) / (OUTER - INNER) * 0.8f;
        float wave = active ? (float) (0.5 + 0.5 * Math.sin(2 * Math.PI * t)) : 0.25f;
        float fade = 1f - (d - INNER) / (OUTER - INNER) * 0.55f;
        paint.setAlpha((int) (255 * (0.35f + 0.65f * wave) * fade));
        canvas.drawCircle(cx + dx * cell, cy + dy * cell, maxR * (0.18f + 0.82f * wave) * fade, paint);
      }
    }
  }

  private void drawRings(Canvas canvas, float cx, float cy, float s) {
    paint.setStyle(Paint.Style.STROKE);
    paint.setStrokeWidth(s * 0.006f);
    for (int i = 0; i < 4; i++) {
      float t = (phase + i / 4f) % 1f;
      paint.setAlpha((int) (200 * (1f - t)));
      canvas.drawCircle(cx, cy, s * (0.2f + 0.3f * t), paint);
    }
  }

  private void drawWave(Canvas canvas, float cx, float cy, float s) {
    paint.setStyle(Paint.Style.FILL);
    int n = 36;
    for (int ring = 0; ring < 3; ring++) {
      float r = s * (0.25f + 0.08f * ring);
      for (int i = 0; i < n; i++) {
        double a = 2 * Math.PI * i / n;
        float w = (float) (0.5 + 0.5 * Math.sin(6 * a + 2 * Math.PI * phase + ring));
        paint.setAlpha((int) (90 + 150 * w));
        canvas.drawCircle(cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, s * (0.004f + 0.008f * w), paint);
      }
    }
  }

  private void drawOrbit(Canvas canvas, float cx, float cy, float s) {
    paint.setStyle(Paint.Style.FILL);
    int n = 14;
    for (int i = 0; i < n; i++) {
      double a = 2 * Math.PI * (i / (double) n + phase);
      paint.setAlpha(60 + (int) (195 * i / n));
      canvas.drawCircle(cx + (float) Math.cos(a) * s * 0.36f, cy + (float) Math.sin(a) * s * 0.36f, s * (0.006f + 0.01f * i / n), paint);
    }
  }
}
