import { useEffect, useRef } from 'react';

export interface CanvasFrame {
  ctx: CanvasRenderingContext2D;
  w: number;
  h: number;
}

/** Size a canvas to its CSS box at the device pixel ratio, then draw in CSS pixels. */
export function fitCanvas(canvas: HTMLCanvasElement): CanvasFrame | null {
  const rect = canvas.getBoundingClientRect();
  if (rect.width < 2 || rect.height < 2) return null;
  const dpr = Math.min(2, window.devicePixelRatio || 1);
  const w = Math.round(rect.width);
  const h = Math.round(rect.height);
  if (canvas.width !== Math.round(w * dpr) || canvas.height !== Math.round(h * dpr)) {
    canvas.width = Math.round(w * dpr);
    canvas.height = Math.round(h * dpr);
  }
  const ctx = canvas.getContext('2d');
  if (!ctx) return null;
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  return { ctx, w, h };
}

/** Run a requestAnimationFrame loop while `active` is true. */
export function useRafLoop(callback: (dt: number) => void, active: boolean) {
  const ref = useRef(callback);
  ref.current = callback;

  useEffect(() => {
    if (!active) return;
    let frame = 0;
    let last = performance.now();
    const tick = (now: number) => {
      const dt = Math.min(64, now - last);
      last = now;
      ref.current(dt);
      frame = requestAnimationFrame(tick);
    };
    frame = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(frame);
  }, [active]);
}

/** Pointer drag on an element, reported in the element's CSS pixel space. */
export function onPointerMove(
  el: HTMLElement | null,
  handler: (x: number, y: number) => void,
) {
  if (!el) return () => undefined;
  const update = (event: PointerEvent) => {
    const rect = el.getBoundingClientRect();
    handler(event.clientX - rect.left, event.clientY - rect.top);
  };
  const down = (event: PointerEvent) => {
    el.setPointerCapture?.(event.pointerId);
    update(event);
  };
  el.addEventListener('pointerdown', down);
  el.addEventListener('pointermove', (event) => {
    if (event.buttons || event.pointerType === 'touch') update(event);
  });
  return () => {
    el.removeEventListener('pointerdown', down);
  };
}
