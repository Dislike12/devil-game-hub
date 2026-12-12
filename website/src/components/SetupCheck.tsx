import { useMemo, useState } from 'react';
import { Icon } from './Icon';
import { Sheet, Spinner } from './ui';
import { copyToClipboard } from '../lib/platform';
import {
  checkFirebaseSetup,
  clearAuthFailure,
  runLiveCheck,
  type LiveCheck,
  type SetupItem,
} from '../lib/setupCheck';

/** Shared panel that explains what is missing in the Firebase console. */
export function SetupCheckContent({ onClose }: { onClose?: () => void }) {
  const [version, setVersion] = useState(0);
  const [copied, setCopied] = useState<string | null>(null);
  const [live, setLive] = useState<LiveCheck[] | null>(null);
  const [running, setRunning] = useState(false);

  const report = useMemo(() => checkFirebaseSetup(), [version]);

  async function copy(text: string, id: string) {
    const ok = await copyToClipboard(text);
    setCopied(ok ? id : null);
    if (ok) window.setTimeout(() => setCopied(null), 1800);
  }

  async function runCheck() {
    setRunning(true);
    setLive(null);
    try {
      setLive(await runLiveCheck());
    } finally {
      setRunning(false);
    }
  }

  return (
    <div className="space-y-3">
      <div
        className={`rounded-xl border p-3 ${
          report.ready ? 'border-green/40 bg-green/10' : 'border-amber/40 bg-amber/10'
        }`}
      >
        <p className={`text-[12.5px] font-bold ${report.ready ? 'text-green' : 'text-amber'}`}>
          {report.ready
            ? 'Sign-in setup looks complete.'
            : `${report.todo.length} ${report.todo.length === 1 ? 'item needs' : 'items need'} attention in the Firebase console.`}
        </p>
        <p className="mt-1 text-[11px] leading-relaxed text-secondary">
          This check reads your <span className="text-white">website/.env</span> file and this
          browser. It cannot read the Firebase console, so a few items ask you to confirm them.
        </p>
        {report.origin && (
          <p className="mt-1 break-all text-[10.5px] text-muted">Site: {report.origin}</p>
        )}
      </div>

      <div className="space-y-1.5">
        {report.items.map((item) => (
          <ItemRow
            key={item.id}
            item={item}
            copied={copied === item.id}
            onCopy={item.copy ? () => void copy(item.copy as string, item.id) : undefined}
          />
        ))}
      </div>

      <div className="rounded-xl border border-edge bg-void/40 p-3">
        <button
          type="button"
          onClick={() => void runCheck()}
          disabled={running}
          className="flex h-10 w-full items-center justify-center gap-2 rounded-xl border border-cyan/60 bg-cyan/10 text-[12px] font-bold text-cyan disabled:opacity-60"
        >
          {running ? <Spinner size={15} /> : <Icon name="wifi-off" size={15} />}
          Run live check with Firebase
        </button>
        <p className="mt-1.5 text-[10px] leading-relaxed text-muted">
          Sends one request to Firebase to test the API key and the Google provider. It creates no
          account and needs no sign-in.
        </p>

        {live && (
          <div className="mt-2 space-y-1.5">
            {live.map((result, index) => (
              <ItemRow
                key={index}
                item={{
                  id: `live-${index}`,
                  level: result.level,
                  title: result.title,
                  detail: result.detail,
                  action: result.action,
                }}
              />
            ))}
          </div>
        )}
      </div>

      <div className="flex items-center justify-between gap-2 pt-1">
        <button
          type="button"
          onClick={() => {
            clearAuthFailure();
            setVersion((v) => v + 1);
            setLive(null);
          }}
          className="text-[11px] text-secondary underline underline-offset-2"
        >
          Clear saved error
        </button>
        {onClose && (
          <button
            type="button"
            onClick={onClose}
            className="rounded-xl border border-edge bg-surfaceLight px-4 py-1.5 text-[12px] font-bold text-white"
          >
            Close
          </button>
        )}
      </div>
    </div>
  );
}

export function SetupCheckSheet({ open, onClose }: { open: boolean; onClose: () => void }) {
  return (
    <Sheet open={open} onClose={onClose} title="Firebase Setup Check">
      {open && <SetupCheckContent onClose={onClose} />}
    </Sheet>
  );
}

function ItemRow({
  item,
  onCopy,
  copied,
}: {
  item: SetupItem;
  onCopy?: () => void;
  copied?: boolean;
}) {
  const dot =
    item.level === 'ok' ? 'bg-green' : item.level === 'todo' ? 'bg-red' : 'bg-amber';
  return (
    <div className="rounded-xl border border-edge bg-surface p-2.5">
      <div className="flex gap-2">
        <span className={`mt-1.5 h-1.5 w-1.5 shrink-0 rounded-full ${dot}`} />
        <div className="min-w-0 flex-1">
          <p className="text-[12px] font-bold leading-snug text-white">{item.title}</p>
          <p className="mt-0.5 break-words text-[10.5px] leading-relaxed text-secondary">
            {item.detail}
          </p>
          {(item.action || onCopy) && (
            <div className="mt-1.5 flex flex-wrap items-center gap-2">
              {item.action && (
                <a
                  href={item.action.url}
                  target="_blank"
                  rel="noreferrer"
                  className="inline-flex items-center gap-1 rounded-lg border border-cyan/50 bg-cyan/10 px-2 py-1 text-[10.5px] font-bold text-cyan"
                >
                  {item.action.label}
                  <Icon name="arrow-right" size={11} />
                </a>
              )}
              {onCopy && (
                <button
                  type="button"
                  onClick={onCopy}
                  className="rounded-lg border border-edge bg-surfaceLight px-2 py-1 text-[10.5px] font-bold text-white"
                >
                  {copied ? 'Copied' : 'Copy domain'}
                </button>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
