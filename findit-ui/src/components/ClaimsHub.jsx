import React, { useState, useEffect } from 'react';
import { api } from '../api';

export default function ClaimsHub({ user, onRefreshStats }) {
  const [activeSubTab, setActiveSubTab] = useState('review'); // 'review', 'myClaims', 'myItems'
  const [claimsForMyItems, setClaimsForMyItems] = useState([]);
  const [myClaims, setMyClaims] = useState([]);
  const [myLost, setMyLost] = useState([]);
  const [myFound, setMyFound] = useState([]);
  const [loading, setLoading] = useState(true);
  const [actionMsg, setActionMsg] = useState('');

  const loadData = async () => {
    if (!user) return;
    setLoading(true);
    try {
      const [reviewClaims, claimsSubmitted, lostList, foundList] = await Promise.all([
        api.getClaimsForMyItems(user.id),
        api.getMyClaims(user.id),
        api.getMyLost(user.id),
        api.getMyFound(user.id),
      ]);
      setClaimsForMyItems(reviewClaims);
      setMyClaims(claimsSubmitted);
      setMyLost(lostList);
      setMyFound(foundList);
    } catch (err) {
      console.error('Failed to load user hub data:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [user]);

  const handleApprove = async (claimId) => {
    if (!confirm('Are you sure you want to approve this claim? The item will be marked RETURNED and claimant will receive your contact info.')) return;
    try {
      await api.approveClaim(claimId, user.id);
      setActionMsg('Claim approved successfully! The item is now marked as returned.');
      loadData();
      if (onRefreshStats) onRefreshStats();
    } catch (err) {
      alert(err.message || 'Approval failed.');
    }
  };

  const handleReject = async (claimId) => {
    if (!confirm('Are you sure you want to reject this claim?')) return;
    try {
      await api.rejectClaim(claimId, user.id);
      setActionMsg('Claim rejected.');
      loadData();
      if (onRefreshStats) onRefreshStats();
    } catch (err) {
      alert(err.message || 'Rejection failed.');
    }
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-6">
      
      {/* Title & Subtabs */}
      <div className="border-b border-slate-200 pb-4 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-900">My Activity & Claims Hub</h2>
          <p className="text-sm text-slate-500">Manage ownership verification, incoming claims, and personal reports</p>
        </div>

        <div className="flex items-center space-x-1 bg-slate-100 p-1 rounded-xl">
          <button
            onClick={() => setActiveSubTab('review')}
            className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition ${
              activeSubTab === 'review'
                ? 'bg-white text-blue-700 shadow-sm'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            Review Claims on My Items ({claimsForMyItems.filter(c => c.status === 'PENDING').length})
          </button>
          <button
            onClick={() => setActiveSubTab('myClaims')}
            className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition ${
              activeSubTab === 'myClaims'
                ? 'bg-white text-blue-700 shadow-sm'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            My Submitted Claims ({myClaims.length})
          </button>
          <button
            onClick={() => setActiveSubTab('myItems')}
            className={`px-3 py-1.5 text-xs font-semibold rounded-lg transition ${
              activeSubTab === 'myItems'
                ? 'bg-white text-blue-700 shadow-sm'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            My Reports ({myLost.length + myFound.length})
          </button>
        </div>
      </div>

      {actionMsg && (
        <div className="p-3 bg-emerald-50 border border-emerald-200 text-emerald-800 rounded-xl text-xs font-medium flex items-center justify-between">
          <span>{actionMsg}</span>
          <button onClick={() => setActionMsg('')} className="text-emerald-600 hover:text-emerald-800 font-bold">&times;</button>
        </div>
      )}

      {loading ? (
        <div className="py-20 text-center space-y-2">
          <div className="w-8 h-8 border-4 border-blue-600 border-t-transparent rounded-full animate-spin mx-auto"></div>
          <p className="text-xs text-slate-500">Loading claims data...</p>
        </div>
      ) : (
        <div>
          {/* TAB 1: Review Claims on My Found Items */}
          {activeSubTab === 'review' && (
            <div className="space-y-4">
              {claimsForMyItems.length === 0 ? (
                <div className="text-center py-12 bg-white rounded-2xl border border-slate-200/80 p-8 space-y-2">
                  <div className="w-12 h-12 bg-slate-100 text-slate-400 rounded-xl flex items-center justify-center mx-auto text-xl">
                    🔍
                  </div>
                  <h4 className="font-semibold text-slate-800">No claims submitted yet</h4>
                  <p className="text-xs text-slate-500">When someone submits a claim for an item you found, it will appear here for verification.</p>
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {claimsForMyItems.map(claim => (
                    <div key={claim.id} className="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm space-y-4">
                      <div className="flex items-center justify-between border-b border-slate-100 pb-3">
                        <div>
                          <span className="text-xs font-bold text-slate-400 uppercase tracking-wider block">Item</span>
                          <span className="font-bold text-slate-900">{claim.foundItemName}</span>
                        </div>
                        <span className={`px-2.5 py-0.5 rounded-full text-xs font-bold uppercase tracking-wider ${
                          claim.status === 'PENDING' ? 'bg-amber-100 text-amber-800' :
                          claim.status === 'APPROVED' ? 'bg-emerald-100 text-emerald-800' : 'bg-rose-100 text-rose-800'
                        }`}>
                          {claim.status}
                        </span>
                      </div>

                      <div className="space-y-2 text-xs">
                        <div>
                          <span className="text-slate-400 font-medium">Claimant: </span>
                          <span className="font-semibold text-slate-800">{claim.claimantName}</span>
                          {claim.status === 'APPROVED' && (
                            <span className="text-slate-600 block mt-0.5">Contact: {claim.claimantPhone} ({claim.claimantEmail})</span>
                          )}
                        </div>

                        <div className="p-3 bg-slate-50 rounded-xl border border-slate-100">
                          <span className="text-slate-500 font-semibold block mb-1">Submitted Proof of Ownership:</span>
                          <p className="text-slate-800 whitespace-pre-line">{claim.proofDetails}</p>
                        </div>
                      </div>

                      {claim.status === 'PENDING' && (
                        <div className="pt-2 flex items-center gap-2">
                          <button
                            onClick={() => handleApprove(claim.id)}
                            className="flex-1 py-2 bg-emerald-600 hover:bg-emerald-700 text-white rounded-lg text-xs font-semibold shadow-sm transition"
                          >
                            Approve & Return
                          </button>
                          <button
                            onClick={() => handleReject(claim.id)}
                            className="flex-1 py-2 bg-slate-100 hover:bg-rose-50 text-slate-600 hover:text-rose-600 border border-slate-200 rounded-lg text-xs font-semibold transition"
                          >
                            Reject Proof
                          </button>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* TAB 2: My Submitted Claims */}
          {activeSubTab === 'myClaims' && (
            <div className="space-y-4">
              {myClaims.length === 0 ? (
                <div className="text-center py-12 bg-white rounded-2xl border border-slate-200/80 p-8 space-y-2">
                  <div className="w-12 h-12 bg-slate-100 text-slate-400 rounded-xl flex items-center justify-center mx-auto text-xl">
                    📋
                  </div>
                  <h4 className="font-semibold text-slate-800">You haven't submitted any claims</h4>
                  <p className="text-xs text-slate-500">Browse the Found Items catalog to claim your lost property.</p>
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {myClaims.map(claim => (
                    <div key={claim.id} className="bg-white rounded-2xl border border-slate-200 p-5 shadow-sm space-y-3">
                      <div className="flex items-center justify-between border-b border-slate-100 pb-3">
                        <h4 className="font-bold text-slate-900 text-base">{claim.foundItemName}</h4>
                        <span className={`px-2.5 py-0.5 rounded-full text-xs font-bold uppercase tracking-wider ${
                          claim.status === 'PENDING' ? 'bg-amber-100 text-amber-800' :
                          claim.status === 'APPROVED' ? 'bg-emerald-100 text-emerald-800' : 'bg-rose-100 text-rose-800'
                        }`}>
                          {claim.status}
                        </span>
                      </div>

                      <div className="space-y-1.5 text-xs text-slate-600">
                        <p><strong>Found Location:</strong> {claim.foundItemLocation}</p>
                        <p><strong>Date Submitted:</strong> {claim.createdAt ? new Date(claim.createdAt).toLocaleDateString() : 'Recent'}</p>
                        <div className="p-2.5 bg-slate-50 rounded-lg border border-slate-100 mt-2">
                          <span className="text-slate-400 font-semibold block mb-0.5">My Proof:</span>
                          <p className="text-slate-700">{claim.proofDetails}</p>
                        </div>
                      </div>

                      {claim.status === 'APPROVED' && (
                        <div className="p-3 bg-emerald-50 rounded-xl border border-emerald-200 text-xs text-emerald-800">
                          <span className="font-bold block mb-0.5">Claim Approved!</span>
                          <span>Finder: <strong>{claim.finderName}</strong>. Check your notifications for contact instructions.</span>
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* TAB 3: My Reported Items */}
          {activeSubTab === 'myItems' && (
            <div className="space-y-6">
              <div>
                <h3 className="text-base font-bold text-slate-900 mb-3 flex items-center gap-2">
                  <span className="w-2 h-2 rounded-full bg-rose-500"></span>
                  My Reported Lost Items ({myLost.length})
                </h3>
                {myLost.length === 0 ? (
                  <p className="text-xs text-slate-400 italic">No lost items reported.</p>
                ) : (
                  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                    {myLost.map(item => (
                      <div key={item.id} className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm space-y-2">
                        <div className="flex justify-between items-start">
                          <h4 className="font-bold text-slate-900 text-sm">{item.name}</h4>
                          <span className="text-[10px] font-bold px-2 py-0.5 rounded bg-slate-100 text-slate-700">{item.status}</span>
                        </div>
                        <p className="text-xs text-slate-500">Location: {item.location} • {item.date}</p>
                      </div>
                    ))}
                  </div>
                )}
              </div>

              <div className="pt-4 border-t border-slate-200">
                <h3 className="text-base font-bold text-slate-900 mb-3 flex items-center gap-2">
                  <span className="w-2 h-2 rounded-full bg-emerald-500"></span>
                  My Reported Found Items ({myFound.length})
                </h3>
                {myFound.length === 0 ? (
                  <p className="text-xs text-slate-400 italic">No found items reported.</p>
                ) : (
                  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
                    {myFound.map(item => (
                      <div key={item.id} className="bg-white p-4 rounded-xl border border-slate-200 shadow-sm space-y-2">
                        <div className="flex justify-between items-start">
                          <h4 className="font-bold text-slate-900 text-sm">{item.name}</h4>
                          <span className={`text-[10px] font-bold px-2 py-0.5 rounded ${
                            item.status === 'RETURNED' ? 'bg-blue-100 text-blue-700' : 'bg-emerald-100 text-emerald-700'
                          }`}>{item.status}</span>
                        </div>
                        <p className="text-xs text-slate-500">Location: {item.location} • {item.date}</p>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}

        </div>
      )}

    </div>
  );
}
