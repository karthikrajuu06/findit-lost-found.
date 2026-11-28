import React, { useState } from 'react';
import { api } from '../api';

export default function ClaimModal({ isOpen, onClose, foundItem, user, onClaimSuccess }) {
  const [proofDetails, setProofDetails] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  if (!isOpen || !foundItem) return null;

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      await api.submitClaim(user.id, {
        foundItemId: foundItem.id,
        proofDetails: proofDetails.trim(),
      });
      onClaimSuccess();
      onClose();
    } catch (err) {
      setError(err.message || 'Failed to submit claim.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 overflow-y-auto bg-slate-900/60 backdrop-blur-sm flex items-center justify-center p-4">
      <div className="bg-white rounded-2xl max-w-md w-full p-6 shadow-2xl relative border border-slate-100">
        
        {/* Close Button */}
        <button
          onClick={onClose}
          className="absolute top-4 right-4 text-slate-400 hover:text-slate-600 transition"
        >
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth="2" d="M6 18L18 6M6 6l12 12" />
          </svg>
        </button>

        <div className="mb-4">
          <span className="px-2.5 py-0.5 rounded-full text-xs font-bold uppercase tracking-wider bg-blue-100 text-blue-700">
            Ownership Verification
          </span>
          <h2 className="text-xl font-bold text-slate-900 mt-2">
            Claim "{foundItem.name}"
          </h2>
          <p className="text-xs text-slate-500 mt-1">
            Found at <strong>{foundItem.location}</strong> on {foundItem.date}
          </p>
        </div>

        {error && (
          <div className="mb-4 p-3 rounded-lg bg-rose-50 border border-rose-200 text-rose-700 text-xs font-medium">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-slate-700 mb-1">
              Proof of Ownership Details *
            </label>
            <p className="text-[11px] text-slate-500 mb-2">
              Describe private details known only to the owner (e.g., wallpaper, contents inside, unique scratch, model/serial number, ID card number).
            </p>
            <textarea
              required
              rows="4"
              placeholder="e.g. The wallet contains a college ID card under the name Rahul and 2 blue Metro cards..."
              value={proofDetails}
              onChange={(e) => setProofDetails(e.target.value)}
              className="w-full px-3.5 py-2 border border-slate-300 rounded-lg text-sm focus:ring-2 focus:ring-blue-500 outline-none transition"
            ></textarea>
          </div>

          <div className="bg-amber-50 p-3 rounded-xl border border-amber-200 text-[11px] text-amber-800 space-y-1">
            <span className="font-bold block">Notice:</span>
            <span>Submitting false claims is prohibited. The finder and admin will review this proof before authorization.</span>
          </div>

          <button
            type="submit"
            disabled={loading}
            className="w-full py-2.5 bg-blue-600 hover:bg-blue-700 disabled:bg-blue-300 text-white font-semibold text-sm rounded-lg shadow-sm transition"
          >
            {loading ? 'Submitting Verification...' : 'Submit Ownership Claim'}
          </button>
        </form>

      </div>
    </div>
  );
}
