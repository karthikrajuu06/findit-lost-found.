import React, { useState } from 'react';
import { api } from '../api';

const CATEGORIES = ['ID_CARD', 'WALLET', 'PHONE', 'KEYS', 'BAG', 'BOOKS', 'ELECTRONICS', 'CLOTHING', 'OTHER'];

export default function ReportModal({ isOpen, onClose, type, user, onReportSuccess }) {
  const [formData, setFormData] = useState({
    name: '',
    category: 'ELECTRONICS',
    location: '',
    date: new Date().toISOString().split('T')[0],
    description: '',
    imagePath: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  if (!isOpen) return null;

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      if (type === 'LOST') {
        await api.reportLost(user.id, formData);
      } else {
        await api.reportFound(user.id, formData);
      }
      onReportSuccess();
      onClose();
    } catch (err) {
      setError(err.message || 'Failed to submit report.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl max-w-lg w-full p-6 shadow-2xl relative border border-slate-100">
        
        {/* Close Button */}
        <button
          onClick={onClose}
          className="absolute top-4 right-4 text-slate-400 hover:text-slate-600 transition"
        >
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>

        {/* Header */}
        <div className="mb-5">
          <span className={`inline-block px-2.5 py-0.5 rounded-full text-xs font-bold uppercase tracking-wider mb-2 ${
            type === 'LOST' ? 'bg-rose-100 text-rose-700' : 'bg-emerald-100 text-emerald-700'
          }`}>
            Report {type} Item
          </span>
          <h2 className="text-xl font-bold text-slate-900">
            {type === 'LOST' ? 'What item did you lose?' : 'What item did you find?'}
          </h2>
          <p className="text-xs text-slate-500 mt-1">
            Provide descriptive details to facilitate automated matching and rightful recovery.
          </p>
        </div>

        {error && (
          <div className="mb-4 p-3 rounded-lg bg-rose-50 border border-rose-200 text-rose-700 text-xs font-medium">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4 text-left">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Item Title / Name *</label>
            <input
              type="text"
              name="name"
              required
              placeholder="e.g. Dell XPS 15 Laptop or Brown Leather Wallet"
              value={formData.name}
              onChange={handleChange}
              className="w-full px-3.5 py-2 border border-slate-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 outline-none transition"
            />
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Category *</label>
              <select
                name="category"
                value={formData.category}
                onChange={handleChange}
                className="w-full px-3.5 py-2 border border-slate-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 outline-none transition bg-white"
              >
                {CATEGORIES.map(c => (
                  <option key={c} value={c}>{c.replace('_', ' ')}</option>
                ))}
              </select>
            </div>

            <div>
              <label className="block text-xs font-semibold text-slate-700 mb-1">Date *</label>
              <input
                type="date"
                name="date"
                required
                value={formData.date}
                onChange={handleChange}
                className="w-full px-3.5 py-2 border border-slate-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 outline-none transition"
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">
              Location {type === 'LOST' ? 'Lost' : 'Found'} *
            </label>
            <input
              type="text"
              name="location"
              required
              placeholder="e.g. Science Block 2nd Floor, Room 204 or Cafeteria"
              value={formData.location}
              onChange={handleChange}
              className="w-full px-3.5 py-2 border border-slate-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 outline-none transition"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">Description & Details</label>
            <textarea
              name="description"
              rows="3"
              placeholder={type === 'LOST' 
                ? 'Describe identifiable details, color, markings...' 
                : 'General description (avoid revealing secret passcode, serial number, etc.)'}
              value={formData.description}
              onChange={handleChange}
              className="w-full px-3.5 py-2 border border-slate-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 outline-none transition"
            ></textarea>
          </div>

          <button
            type="submit"
            disabled={loading}
            className={`w-full py-2.5 text-white font-semibold text-sm rounded-lg shadow-sm transition ${
              type === 'LOST'
                ? 'bg-rose-600 hover:bg-rose-700 disabled:bg-rose-300'
                : 'bg-emerald-600 hover:bg-emerald-700 disabled:bg-emerald-300'
            }`}
          >
            {loading ? 'Submitting Report...' : `Publish ${type} Item Report`}
          </button>
        </form>

      </div>
    </div>
  );
}
