import { useEffect, useState } from 'react';
import { Package, Store, Truck } from 'lucide-react';
import api from '../../services/api';
import StatCard from '../../components/dashboard/StatCard';
import StatusBadge from '../../components/common/StatusBadge';

export default function SellerDashboard() {
  const [products, setProducts] = useState([]);
  const [orders, setOrders] = useState([]);
  const [deliveries, setDeliveries] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([
      api.get('/seller/products').catch((e) => { setError(e.response?.data?.message || ''); return { data: { data: [] } }; }),
      api.get('/seller/orders').catch(() => ({ data: { data: [] } })),
      api.get('/seller/deliveries').catch(() => ({ data: { data: [] } })),
    ]).then(([pRes, oRes, dRes]) => {
      setProducts(pRes.data.data || []);
      setOrders(oRes.data.data || []);
      setDeliveries(dRes.data.data || []);
    });
  }, []);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <h1 className="text-3xl font-bold text-slate-900 dark:text-white">Seller Dashboard</h1>
      <p className="text-slate-500 dark:text-slate-400 mt-1">Manage your store, products, orders, and deliveries.</p>

      {error && (
        <div className="mt-4 p-4 rounded-2xl bg-amber-50 dark:bg-amber-950/40 border border-amber-200 dark:border-amber-800 text-amber-800 dark:text-amber-300 text-sm">
          {error}
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-6 mt-8">
        <StatCard title="Active Products" value={products.length} icon={Store} color="brand" />
        <StatCard title="Incoming Orders" value={orders.length} icon={Package} color="blue" />
        <StatCard title="Deliveries" value={deliveries.length} icon={Truck} color="purple" />
      </div>

      <div className="mt-10 bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-bold text-slate-900 dark:text-white">Recent Seller Orders</h2>
        </div>
        {orders.length === 0 ? (
          <p className="text-sm text-slate-500 dark:text-slate-400">No orders yet.</p>
        ) : (
          <div className="space-y-3">
            {orders.map((o) => (
              <div key={o.id} className="p-4 rounded-xl bg-slate-50 dark:bg-slate-800/60 flex flex-wrap items-center justify-between gap-4">
                <div>
                  <p className="font-bold text-slate-900 dark:text-white">{o.sellerOrderNumber}</p>
                  <p className="text-xs text-slate-500 dark:text-slate-400">
                    Net Earnings (after 2% commission): <span className="font-semibold text-emerald-700 dark:text-emerald-400">{Number(o.sellerNetAmount).toLocaleString()} ETB</span>
                  </p>
                </div>
                <div className="flex items-center gap-2">
                  <StatusBadge status={o.status} />
                  <StatusBadge status={o.deliveryStatus} />
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
