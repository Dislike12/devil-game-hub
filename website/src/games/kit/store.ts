import { useEffect, useState } from 'react';

const PREFIX = 'dgh_best_';

export function readBest(key: string): number {
  try {
    return Number(localStorage.getItem(PREFIX + key) || 0) || 0;
  } catch {
    return 0;
  }
}

export function writeBest(key: string, value: number) {
  try {
    const current = readBest(key);
    if (value > current) localStorage.setItem(PREFIX + key, String(Math.round(value)));
  } catch {
    /* storage can be blocked */
  }
}

/** High score for one game, kept in localStorage. */
export function useBest(key: string) {
  const [best, setBest] = useState(() => readBest(key));

  useEffect(() => {
    setBest(readBest(key));
  }, [key]);

  const submit = (value: number) => {
    setBest((prev) => {
      const next = Math.max(prev, Math.round(value));
      writeBest(key, next);
      return next;
    });
  };

  return { best, submit };
}

/** Lock the page while a game is on screen so the shell never scrolls behind it. */
export function useGameLock() {
  useEffect(() => {
    const root = document.documentElement;
    const prev = root.style.overscrollBehavior;
    root.style.overscrollBehavior = 'none';
    return () => {
      root.style.overscrollBehavior = prev;
    };
  }, []);
}
