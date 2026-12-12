/**
 * Older Android WebViews do not ship CanvasRenderingContext2D.roundRect.
 * The canvas games use it for neon blocks and cards, so add a small fallback.
 */
export function installCanvasPolyfill() {
  if (typeof CanvasRenderingContext2D === 'undefined') return;
  const proto = CanvasRenderingContext2D.prototype as unknown as Record<string, unknown>;
  if (typeof proto.roundRect === 'function') return;

  proto.roundRect = function (this: CanvasRenderingContext2D, x: number, y: number, w: number, h: number, radii?: number | number[]) {
    const first = Array.isArray(radii) ? radii[0] ?? 0 : radii ?? 0;
    const r = Math.max(0, Math.min(first, Math.abs(w) / 2, Math.abs(h) / 2));
    this.moveTo(x + r, y);
    this.lineTo(x + w - r, y);
    this.quadraticCurveTo(x + w, y, x + w, y + r);
    this.lineTo(x + w, y + h - r);
    this.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
    this.lineTo(x + r, y + h);
    this.quadraticCurveTo(x, y + h, x, y + h - r);
    this.lineTo(x, y + r);
    this.quadraticCurveTo(x, y, x + r, y);
  };
}
