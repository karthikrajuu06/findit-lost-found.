import React from 'react';
import { api } from '../api';

export default function NotificationsModal({ isOpen, onClose, notifications, user, onRefresh }) {
  if (!isOpen) return null;

  const handleMarkAll = async () => {
    try {
      await api.markAllAsRead(user.id);
      onRefresh();
    } catch (e) {
      console.error(e);
    }
  };

  const handleMarkOne = async (id) => {
    try {
      await api.markAsRead(id, user.id);
      onRefresh();
    } catch (e) {
      console.error(e);
    }
  };

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl relative border border-slate-100 flex flex-col max-h-[80vh]">
        
        {/* Header */}
        <div className="flex items-center justify-between border-b border-slate-100 pb-4 mb-4">
          <div className="flex items-center space-x-2">
            <div className="w-8 h-8 rounded-lg bg-blue-100 text-blue-600 flex items-center justify-center">
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M15 17h5l-1.405-1.405A2.032 2.032 0 0118 14.158V11a6.002 6.002 0 00-4-5.659V5a2 2 0 10-4 0v.341C7.67 6.165 6 8.388 6 11v3.159c0 .538-.214 1.055-.595 1.436L4 17h5m6 0v1a3 3 0 11-6 0v-1m6 0H9" />
              </svg>
            </div>
            <h3 className="text-lg font-bold text-slate-900">Notifications</h3>
          </div>
          
          <div className="flex items-center space-x-2">
            {notifications.some(n => !n.isRead) && (
              <button
                onClick={handleMarkAll}
                className="text-xs text-blue-600 hover:text-blue-800 font-semibold transition"
              >
                Mark all read
              </button>
            )}
            <button onClick={onClose} className="text-slate-400 hover:text-slate-600 p-1">
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
        </div>

        {/* List */}
        <div className="overflow-y-auto space-y-2.5 flex-1 pr-1">
          {notifications.length === 0 ? (
            <div className="py-12 text-center text-slate-400 text-xs">
              No notifications yet. You're all caught up!
            </div>
          ) : (
            notifications.map(n => (
              <div
                key={n.id}
                onClick={() => !n.isRead && handleMarkOne(n.id)}
                className={`p-3.5 rounded-xl border text-xs transition cursor-pointer ${
                  n.isRead
                    ? 'bg-slate-50 border-slate-100 text-slate-600'
                    : 'bg-blue-50/70 border-blue-200 text-slate-900 font-medium shadow-sm'
                }`}
              >
                <div className="flex items-start justify-between gap-2">
                  <p className="flex-1 leading-relaxed">{n.message}</p>
                  {!n.isRead && (
                    <span className="w-2 h-2 rounded-full bg-blue-600 flex-shrink-0 mt-1"></span>
                  )}
                </div>
                <span className="text-[10px] text-slate-400 block mt-2">
                  {n.createdAt ? new Date(n.createdAt).toLocaleString() : 'Just now'}
                </span>
              </div>
            ))
          )}
        </div>

      </div>
    </div>
  );
}
