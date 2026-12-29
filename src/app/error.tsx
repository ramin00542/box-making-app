"use client";
export default function ErrorPage({ reset }: { reset: () => void }) {
  return (
    <div className="page"><div className="empty-state">
      <h1>چیزی درست کار نکرد</h1>
      <p>دوباره تلاش کن؛ اگر باز هم شد، صفحه را تازه کن.</p>
      <button type="button" className="btn btn-primary" onClick={reset}>تلاش دوباره</button>
    </div></div>
  );
}
