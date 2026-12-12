/**
 * Local, vector game thumbnails. They keep the card art inside the bundle, so
 * the library has no external image requests and every card always renders.
 */

export type GameArtKind =
  | 'ludo'
  | 'chess'
  | 'racing'
  | 'shooter'
  | 'tetris'
  | 'snake'
  | '2048'
  | 'bricks'
  | 'tictactoe'
  | 'memory'
  | 'penalty';

const ART: Record<GameArtKind, (accent: string) => React.ReactNode> = {
  ludo: (a) => (
    <g>
      <rect x="26" y="26" width="108" height="108" rx="12" fill="#0B0B14" stroke={a} strokeWidth="2" />
      {[0, 1].map((row) =>
        [0, 1].map((col) => (
          <rect
            key={`${row}-${col}`}
            x={34 + col * 52}
            y={34 + row * 52}
            width="40"
            height="40"
            rx="8"
            fill={['#EF4444', '#22C55E', '#3B82F6', '#F59E0B'][row * 2 + col]}
            opacity="0.85"
          />
        )),
      )}
      <circle cx="80" cy="80" r="9" fill="#fff" opacity="0.9" />
      <path d="M34 80h92M80 34v92" stroke={a} strokeWidth="1.4" opacity="0.5" />
    </g>
  ),
  chess: (a) => (
    <g fill={a}>
      <path d="M52 108h56l-6-10H58z" opacity="0.9" />
      <path d="M60 96h40l-5-26c8-6 6-18-4-20 3-8-3-16-11-16s-14 8-11 16c-10 2-12 14-4 20z" opacity="0.85" />
      <circle cx="114" cy="42" r="12" fill="none" stroke={a} strokeWidth="4" />
      <path d="M99 58c8 4 8 14 0 18" fill="none" stroke={a} strokeWidth="4" />
    </g>
  ),
  racing: (a) => (
    <g>
      <path d="M46 132 66 42h28l20 90z" fill="#161622" stroke={a} strokeWidth="2" />
      <path d="M80 44v88" stroke="#00F0FF" strokeWidth="2" strokeDasharray="8 10" opacity="0.8" />
      <rect x="70" y="94" width="20" height="30" rx="6" fill={a} />
      <rect x="73" y="98" width="14" height="8" rx="3" fill="#08080E" opacity="0.6" />
      <rect x="64" y="112" width="6" height="10" rx="2" fill="#fff" opacity="0.7" />
      <rect x="90" y="112" width="6" height="10" rx="2" fill="#fff" opacity="0.7" />
      <path d="M20 60h18M122 60h18M20 84h18M122 84h18" stroke={a} strokeWidth="3" opacity="0.45" />
    </g>
  ),
  shooter: (a) => (
    <g>
      <path d="M80 34l16 30h-9v22h-14V64h-9z" fill="#fff" opacity="0.92" />
      <path d="M80 96l8 16h-16z" fill={a} />
      <circle cx="40" cy="52" r="4" fill={a} />
      <circle cx="124" cy="66" r="3" fill="#FF007F" />
      <circle cx="52" cy="26" r="2" fill="#00F0FF" />
      <circle cx="112" cy="30" r="2" fill="#fff" opacity="0.7" />
      <path d="M80 24v-8M22 96h24M114 96h24" stroke={a} strokeWidth="2" opacity="0.5" />
    </g>
  ),
  tetris: (a) => (
    <g>
      <rect x="34" y="30" width="22" height="22" rx="4" fill="#00F0FF" opacity="0.9" />
      <rect x="58" y="30" width="22" height="22" rx="4" fill="#A855F7" opacity="0.9" />
      <rect x="58" y="54" width="22" height="22" rx="4" fill="#FF007F" opacity="0.9" />
      <rect x="82" y="54" width="22" height="22" rx="4" fill={a} opacity="0.9" />
      <rect x="34" y="86" width="22" height="22" rx="4" fill="#F59E0B" opacity="0.85" />
      <rect x="58" y="86" width="22" height="22" rx="4" fill="#22C55E" opacity="0.85" />
      <rect x="82" y="86" width="22" height="22" rx="4" fill="#3B82F6" opacity="0.85" />
      <rect x="106" y="86" width="22" height="22" rx="4" fill="#A855F7" opacity="0.7" />
    </g>
  ),
  snake: (a) => (
    <g fill={a}>
      <path d="M40 100h20v-18h20v18h20V64h20v18h14" fill="none" stroke={a} strokeWidth="12" strokeLinecap="round" strokeLinejoin="round" />
      <circle cx="120" cy="42" r="7" fill="#FF007F" />
      <circle cx="46" cy="100" r="8" fill="#00F0FF" />
      <circle cx="72" cy="46" r="3" fill="#fff" opacity="0.6" />
      <circle cx="96" cy="30" r="2" fill="#fff" opacity="0.4" />
    </g>
  ),
  '2048': (a) => (
    <g>
      {[
        [34, 34, '#C084FC', '2'],
        [74, 34, '#FF007F', '4'],
        [34, 74, '#38BDF8', '8'],
      ].map(([x, y, color], i) => (
        <rect key={i} x={Number(x)} y={Number(y)} width="34" height="34" rx="7" fill={String(color)} opacity="0.28" />
      ))}
      <rect x="74" y="74" width="46" height="46" rx="8" fill={a} opacity="0.9" />
      <text x="97" y="105" textAnchor="middle" fontSize="19" fontWeight="900" fill="#08080E">
        16
      </text>
      <rect x="34" y="74" width="34" height="34" rx="7" fill="#38BDF8" opacity="0.22" />
    </g>
  ),
  bricks: (a) => (
    <g>
      {[0, 1, 2].map((row) =>
        [0, 1, 2, 3].map((col) => (
          <rect
            key={`${row}-${col}`}
            x={28 + col * 28 + (row % 2 ? 4 : 0)}
            y={30 + row * 16}
            width="22"
            height="11"
            rx="3"
            fill={[a, '#00F0FF', '#FF007F', '#A855F7'][(row + col) % 4]}
            opacity={0.55 + row * 0.12}
          />
        )),
      )}
      <rect x="72" y="88" width="16" height="16" rx="4" fill="#fff" opacity="0.9" />
      <rect x="52" y="118" width="56" height="9" rx="4" fill={a} />
      <path d="M60 108l-8 8M104 104l6 10" stroke="#fff" strokeWidth="2" opacity="0.4" />
    </g>
  ),
  tictactoe: (a) => (
    <g>
      <rect x="34" y="30" width="92" height="92" rx="14" fill="none" stroke={a} strokeWidth="2" opacity="0.45" />
      <path d="M65 30v92M95 30v92M34 60h92M34 92h92" stroke={a} strokeWidth="2" opacity="0.45" />
      <path d="M42 38l14 14M56 38L42 52M76 68l14 14M90 68L76 82" stroke="#00F0FF" strokeWidth="5" strokeLinecap="round" />
      <circle cx="111" cy="46" r="8" fill="none" stroke="#FF007F" strokeWidth="5" />
      <circle cx="50" cy="106" r="8" fill="none" stroke="#FF007F" strokeWidth="5" />
    </g>
  ),
  memory: (a) => (
    <g>
      {[0, 1, 2, 3].map((i) => (
        <rect
          key={i}
          x={32 + (i % 2) * 50}
          y={32 + Math.floor(i / 2) * 50}
          width="42"
          height="42"
          rx="9"
          fill={i % 2 === 0 ? a : '#12121D'}
          stroke={a}
          strokeWidth="1.5"
          opacity="0.8"
        />
      ))}
      <path d="M52 52l3 7 7 3-7 3-3 7-3-7-7-3 7-3z" fill="#fff" opacity="0.9" />
      <circle cx="103" cy="103" r="9" fill="#FF007F" opacity="0.85" />
    </g>
  ),
  penalty: (a) => (
    <g>
      <rect x="24" y="34" width="112" height="58" rx="6" fill="none" stroke="#fff" strokeWidth="3" opacity="0.55" />
      <path d="M24 34h112M24 92h112M24 34v58M136 34v58" stroke={a} strokeWidth="1" opacity="0.35" />
      <circle cx="80" cy="102" r="11" fill="#fff" opacity="0.95" />
      <path d="M76 94h8v-4h-8z" fill={a} />
      <circle cx="124" cy="52" r="9" fill={a} opacity="0.85" />
      <path d="M114 62l-8 10M134 62l8 10" stroke={a} strokeWidth="4" strokeLinecap="round" />
      <path d="M28 118h104" stroke="#fff" strokeWidth="2" opacity="0.3" />
    </g>
  ),
};

export function GameThumb({
  game,
  className = '',
}: {
  game: { title: string; thumbnailUrl?: string; art?: string; accent?: string };
  className?: string;
}) {
  if (game.thumbnailUrl) {
    return <img src={game.thumbnailUrl} alt={game.title} loading="lazy" className={`h-full w-full object-cover ${className}`} />;
  }
  if (game.art) {
    return <GameArt kind={game.art as GameArtKind} accent={game.accent || '#A855F7'} className={className} />;
  }
  return (
    <div className={`relative flex h-full w-full items-center justify-center bg-gradient-to-br from-purple/40 to-void ${className}`}>
      <span className="text-[10px] font-black uppercase tracking-widest text-cyan/80">DEVIL</span>
    </div>
  );
}

export function GameArt({
  kind,
  accent,
  className = '',
  label,
}: {
  kind: GameArtKind;
  accent: string;
  className?: string;
  label?: string;
}) {
  return (
    <div
      className={`relative flex items-center justify-center overflow-hidden ${className}`}
      style={{
        background: `radial-gradient(120% 90% at 20% 0%, ${accent}44 0%, transparent 60%), linear-gradient(160deg, #171326 0%, #0A0A12 70%)`,
      }}
    >
      <div
        className="pointer-events-none absolute -right-8 -top-8 h-24 w-24 rounded-full blur-2xl"
        style={{ background: `${accent}55` }}
      />
      <svg viewBox="0 0 160 160" className="relative h-[86%] w-[86%]" aria-hidden="true">
        {ART[kind] ? ART[kind](accent) : null}
      </svg>
      {label && (
        <span className="absolute bottom-1.5 left-2 text-[9px] font-black uppercase tracking-[0.18em] text-white/45">
          {label}
        </span>
      )}
    </div>
  );
}
