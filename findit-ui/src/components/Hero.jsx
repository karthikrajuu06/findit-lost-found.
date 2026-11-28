import React from 'react';

export default function Hero({ stats, activeTab, setActiveTab, onOpenReport }) {
  return (
    <div className="bg-gradient-to-b from-blue-50/70 via-indigo-50/30 to-slate-50 border-b border-slate-200/60 py-10 px-4 sm:px-6 lg:px-8">
      <div className="max-w-5xl mx-auto text-center space-y-4">
        <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-semibold bg-blue-100 text-blue-700 border border-blue-200 shadow-sm">
          <span className="w-2 h-2 rounded-full bg-blue-600 animate-ping"></span>
          Instant Community Recovery Engine
        </span>
        <h1 className="text-3xl sm:text-4xl font-extrabold text-slate-900 tracking-tight">
          Misplaced something valuable? <br className="hidden sm:inline" />
          <span className="text-blue-600">FindIt connects finders and owners instantly.</span>
        </h1>
        <p className="max-w-2xl mx-auto text-slate-600 text-sm sm:text-base">
          Report lost belongings, browse items found on campus or office premises, and submit secure ownership claims with end-to-end verification.
        </p>

        {/* Quick Action CTAs */}
        <div className="pt-2 flex flex-wrap items-center justify-center gap-3">
          <button
            onClick={() => onOpenReport('LOST')}
            className="px-5 py-2.5 rounded-xl bg-rose-600 hover:bg-rose-700 text-white font-medium text-sm shadow-md shadow-rose-600/20 transition flex items-center space-x-2"
          >
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z" />
            </svg>
            <span>I Lost Something</span>
          </button>
          <button
            onClick={() => onOpenReport('FOUND')}
            className="px-5 py-2.5 rounded-xl bg-emerald-600 hover:bg-emerald-700 text-white font-medium text-sm shadow-md shadow-emerald-600/20 transition flex items-center space-x-2"
          >
            <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            <span>I Found Something</span>
          </button>
        </div>

        {/* Live Metrics Row */}
        {stats && (
          <div className="pt-6 grid grid-cols-2 sm:grid-cols-4 gap-3 max-w-3xl mx-auto text-left">
            <div className="bg-white p-3.5 rounded-xl border border-slate-200/80 shadow-sm">
              <span className="text-xs font-medium text-slate-500 uppercase tracking-wider block">Registered Users</span>
              <span className="text-2xl font-bold text-slate-900">{stats.totalUsers}</span>
            </div>
            <div className="bg-white p-3.5 rounded-xl border border-slate-200/80 shadow-sm">
              <span className="text-xs font-medium text-rose-500 uppercase tracking-wider block">Open Lost Items</span>
              <span className="text-2xl font-bold text-rose-600">{stats.openLostItems}</span>
            </div>
            <div className="bg-white p-3.5 rounded-xl border border-slate-200/80 shadow-sm">
              <span className="text-xs font-medium text-emerald-500 uppercase tracking-wider block">Available Found</span>
              <span className="text-2xl font-bold text-emerald-600">{stats.openFoundItems}</span>
            </div>
            <div className="bg-white p-3.5 rounded-xl border border-slate-200/80 shadow-sm">
              <span className="text-xs font-medium text-blue-500 uppercase tracking-wider block">Items Returned</span>
              <span className="text-2xl font-bold text-blue-600">{stats.resolvedFoundItems}</span>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
