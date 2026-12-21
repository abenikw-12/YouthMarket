import { useEffect, useState } from 'react';
import { Users, Store, ShoppingBag, DollarSign, Check, X } from 'lucide-react';
import api from '../../services/api';
import StatCard from '../../components/dashboard/StatCard';
import StatusBadge from '../../components/common/StatusBadge';

export default function AdminDashboard() {
  const [stats, setStats] = useState({});
  const [sellers, setSellers] = useState([]);

  const loadData = () => {
    api.get('/admin/dashboard').then((res) => setStats(res.data.data || {})).catch(() => {});
    api.get('/admin/sellers').then((res) => setSellers(res.data.data || [])).catch(() => {});
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleApprove = async (id) => {
    await api.put(`/admin/sellers/${id}/approve`);
    loadData();
  };

  const handleReject = async (id) => {
    await api.put(`/admin/sellers/${id}/reject`, { reason: 'Does not meet marketplace requirements' });
    loadData();
  };

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <h1 className="text-3xl font-bold text-slate-900 dark:text-white">Admin Control Center</h1>
      <p className="text-slate-500 dark:text-slate-400 mt-1">Platform-wide statistics, seller approvals, and commission monitoring.</p>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6 mt-8">
        <StatCard title="Total Users" value={stats.totalUsers ?? 0} icon={Users} color="brand" />
        <StatCard title="Total Stores" value={stats.totalStores ?? 0} icon={Store} color="blue" />
        <StatCard title="Total Orders" value={stats.totalOrders ?? 0} icon={ShoppingBag} color="amber" />
        <StatCard title="Commissions Recorded" value={stats.totalCommissions ?? 0} icon={DollarSign} color="purple" />
      </div>

      <div className="mt-10 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
        <h2 className="text-lg font-bold text-slate-900 dark:text-white mb-4">Seller Applications</h2>
        {sellers.length === 0 ? (
          <p className="text-sm text-slate-500 dark:text-slate-400">No seller applications found.</p>
        ) : (
          <div className="space-y-3">
            {sellers.map((s) => (
              <div key={s.id} className="p-4 rounded-xl bg-slate-50 dark:bg-slate-800/60 flex flex-wrap items-center justify-between gap-4">
                <div>
                  <p className="font-bold text-slate-900 dark:text-white">{s.businessName}</p>
                  <p className="text-xs text-slate-500 dark:text-slate-400">{s.city} • {s.businessPhone}</p>
                </div>
                <div className="flex items-center gap-2">
                  <StatusBadge status={s.approvalStatus} />
                  {s.approvalStatus === 'PENDING' && (
                    <>
                      <button
                        onClick={() => handleApprove(s.id)}
                        className="p-1.5 rounded-lg bg-emerald-600 text-white hover:bg-emerald-700 transition-colors"
                        title="Approve"
                      >
                        <Check className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => handleReject(s.id)}
                        className="p-1.5 rounded-lg bg-rose-600 text-white hover:bg-rose-700 transition-colors"
                        title="Reject"
                      >
                        <X className="w-4 h-4" />
                      </button>
                    </>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
