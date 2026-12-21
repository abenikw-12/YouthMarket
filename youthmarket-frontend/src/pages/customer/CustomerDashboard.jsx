import { useEffect, useState } from 'react';
import { Package, Truck } from 'lucide-react';
import api from '../../services/api';
import StatusBadge from '../../components/common/StatusBadge';
import { useAuth } from '../../context/AuthContext';

export default function CustomerDashboard() {
  const { user } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/orders/my')
      .then((res) => setOrders(res.data.data || []))
      .catch(() => setOrders([]))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <h1 className="text-3xl font-bold text-slate-900 dark:text-white">Welcome, {user?.fullName}</h1>
      <p className="text-slate-500 dark:text-slate-400 mt-1">Track your multi-vendor orders and separate seller deliveries.</p>

      <div className="mt-8 space-y-6">
        {loading ? (
          <div className="space-y-4">
            {[1, 2].map((n) => (
              <div key={n} className="h-36 bg-slate-200 dark:bg-slate-800 rounded-2xl animate-pulse" />
            ))}
          </div>
        ) : orders.length === 0 ? (
          <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-10 text-center text-slate-500 dark:text-slate-400">
            You haven&apos;t placed any orders yet.
          </div>
        ) : (
          orders.map((order) => (
            <div key={order.id} className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
              <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-100 dark:border-slate-800 pb-4">
                <div>
                  <span className="text-xs text-slate-400">Order Number</span>
                  <h3 className="font-bold text-slate-900 dark:text-white flex items-center gap-2">
                    <Package className="w-4 h-4 text-brand-600 dark:text-brand-400" /> {order.orderNumber}
                  </h3>
                </div>
                <div className="flex items-center gap-3">
                  <StatusBadge status={order.paymentStatus} />
                  <StatusBadge status={order.overallStatus} />
                  <span className="font-bold text-slate-900 dark:text-white">{Number(order.totalAmount).toLocaleString()} ETB</span>
                </div>
              </div>

              <div className="mt-4 space-y-3">
                {order.sellerOrders?.map((so) => (
                  <div key={so.id} className="bg-slate-50 dark:bg-slate-800/60 rounded-xl p-4 flex flex-wrap items-center justify-between gap-3">
                    <div>
                      <p className="font-semibold text-slate-900 dark:text-white">{so.storeName}</p>
                      <p className="text-xs text-slate-500 dark:text-slate-400">
                        {so.items?.length} item(s) • Delivery Fee: {Number(so.deliveryFee).toLocaleString()} ETB
                      </p>
                      {so.trackingCode && (
                        <p className="text-xs text-brand-700 dark:text-brand-400 font-medium mt-1 flex items-center gap-1">
                          <Truck className="w-3.5 h-3.5" /> Tracking: {so.trackingCode}
                        </p>
                      )}
                    </div>
                    <div className="flex items-center gap-2">
                      <StatusBadge status={so.deliveryStatus} />
                    </div>
                  </div>
                ))}
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
