import React, { useState, useEffect } from 'react';
import { api } from '../api';

export default function AdminPanel({ user, onRefreshStats }) {
  const [users, setUsers] = useState([]);
  const [claims, setClaims] = useState([]);
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadAdminData = async () => {
    setLoading(true);
    try {
      const [uList, cList, sData] = await Promise.all([
        api.getAllUsers(),
        api.getAllClaims(),
        api.getStats(),
      ]);
      setUsers(uList);
      setClaims(cList);
      setStats(sData);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAdminData();
  }, []);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      <div>
        <div className="flex items-center space-x-2">
          <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-purple-100 text-purple-700 uppercase tracking-wider">
            Admin Governance
          </span>
        </div>
        <h2 className="text-2xl font-bold text-slate-900 mt-1">Platform Control Dashboard</h2>
        <p className="text-sm text-slate-500">Monitor all institutional users, oversee claims resolution, and manage platform safety.</p>
      </div>

      {/* Metrics Row */}
      {stats && (
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
          <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
            <span className="text-xs font-semibold text-slate-400 uppercase tracking-wider">Total Members</span>
            <div className="text-3xl font-extrabold text-slate-900 mt-1">{stats.totalUsers}</div>
          </div>
          <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
            <span className="text-xs font-semibold text-rose-500 uppercase tracking-wider">Lost Reports</span>
            <div className="text-3xl font-extrabold text-rose-600 mt-1">{stats.totalLostItems}</div>
          </div>
          <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
            <span className="text-xs font-semibold text-emerald-500 uppercase tracking-wider">Found Reports</span>
            <div className="text-3xl font-extrabold text-emerald-600 mt-1">{stats.totalFoundItems}</div>
          </div>
          <div className="bg-white p-5 rounded-2xl border border-slate-200 shadow-sm">
            <span className="text-xs font-semibold text-blue-500 uppercase tracking-wider">Total Claims Filed</span>
            <div className="text-3xl font-extrabold text-blue-600 mt-1">{stats.totalClaims}</div>
          </div>
        </div>
      )}

      {/* Tables Row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        
        {/* User Management Table */}
        <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
          <div className="p-4 border-b border-slate-100 flex items-center justify-between">
            <h3 className="font-bold text-slate-900 text-sm">Registered Members ({users.length})</h3>
          </div>
          <div className="overflow-x-auto max-h-96">
            <table className="w-full text-left text-xs">
              <thead className="bg-slate-50 text-slate-500 uppercase tracking-wider border-b border-slate-100">
                <tr>
                  <th className="py-2.5 px-4 font-semibold">User</th>
                  <th className="py-2.5 px-4 font-semibold">Contact</th>
                  <th className="py-2.5 px-4 font-semibold">Role</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {users.map(u => (
                  <tr key={u.id} className="hover:bg-slate-50">
                    <td className="py-2.5 px-4 font-semibold text-slate-900">{u.name}</td>
                    <td className="py-2.5 px-4 text-slate-500">
                      <div>{u.email}</div>
                      <div className="text-[10px]">{u.phone}</div>
                    </td>
                    <td className="py-2.5 px-4">
                      <span className={`px-2 py-0.5 rounded text-[10px] font-bold ${
                        u.role === 'ADMIN' ? 'bg-purple-100 text-purple-700' : 'bg-slate-100 text-slate-700'
                      }`}>
                        {u.role}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>

        {/* All Claims Oversight */}
        <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
          <div className="p-4 border-b border-slate-100 flex items-center justify-between">
            <h3 className="font-bold text-slate-900 text-sm">Claims Ledger ({claims.length})</h3>
          </div>
          <div className="overflow-y-auto max-h-96 p-4 space-y-3">
            {claims.map(c => (
              <div key={c.id} className="p-3 bg-slate-50 rounded-xl border border-slate-200/60 text-xs space-y-1">
                <div className="flex justify-between font-bold text-slate-800">
                  <span>{c.foundItemName}</span>
                  <span className={`px-2 py-0.5 rounded-full text-[10px] uppercase ${
                    c.status === 'PENDING' ? 'bg-amber-100 text-amber-800' :
                    c.status === 'APPROVED' ? 'bg-emerald-100 text-emerald-800' : 'bg-rose-100 text-rose-800'
                  }`}>
                    {c.status}
                  </span>
                </div>
                <div className="text-slate-500">Claimant: {c.claimantName} ({c.claimantEmail})</div>
                <div className="text-slate-700 bg-white p-2 rounded border border-slate-100 font-mono text-[11px]">
                  {c.proofDetails}
                </div>
              </div>
            ))}
          </div>
        </div>

      </div>

    </div>
  );
}
