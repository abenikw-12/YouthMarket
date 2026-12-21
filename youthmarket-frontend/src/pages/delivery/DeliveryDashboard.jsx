import { useEffect, useState } from 'react';
import { Truck, MapPin, Phone } from 'lucide-react';
import api from '../../services/api';
import StatusBadge from '../../components/common/StatusBadge';

export default function DeliveryDashboard() {
  const [deliveries, setDeliveries] = useState([]);
  const [loading, setLoading] = useState(true);

  const loadDeliveries = () => {
    api.get('/delivery/assigned')
      .then((res) => setDeliveries(res.data.data || []))
      .catch(() => setDeliveries([]))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadDeliveries();
  }, []);

  const updateStatus = async (id, status) => {
    await api.put(`/delivery/assigned/${id}/status`, { status, notes: `Updated to ${status}` });
    loadDeliveries();
  };

  return (
    <div className="max-w-4xl mx-auto px-4 py-10">
      <h1 className="text-3xl font-bold text-slate-900 dark:text-white flex items-center gap-2">
        <Truck className="w-7 h-7 text-brand-600 dark:text-brand-400" /> Assigned Deliveries
      </h1>
      <p className="text-slate-500 dark:text-slate-400 mt-1">Mobile-friendly portal for your assigned YouthMarket deliveries.</p>

      <div className="mt-6 space-y-4">
        {loading ? (
          <div className="space-y-4">
            {[1, 2].map((n) => (
              <div key={n} className="h-36 bg-slate-200 dark:bg-slate-800 rounded-2xl animate-pulse" />
            ))}
          </div>
        ) : deliveries.length === 0 ? (
          <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-10 text-center text-slate-500 dark:text-slate-400">
            No deliveries assigned to you yet.
          </div>
        ) : (
          deliveries.map((d) => (
            <div key={d.id} className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-5 space-y-3 shadow-sm">
              <div className="flex items-center justify-between">
                <span className="font-bold text-slate-900 dark:text-white">{d.trackingCode}</span>
                <StatusBadge status={d.status} />
              </div>
              <div className="text-sm text-slate-600 dark:text-slate-300 space-y-1">
                <p className="font-semibold text-slate-800 dark:text-slate-100">{d.recipientName}</p>
                <p className="flex items-center gap-1.5"><Phone className="w-4 h-4 text-slate-400" /> {d.recipientPhone}</p>
                <p className="flex items-center gap-1.5"><MapPin className="w-4 h-4 text-slate-400" /> {d.city}, {d.subCity} — {d.streetAddress}</p>
              </div>
              <div className="flex flex-wrap gap-2 pt-2">
                {['ACCEPTED', 'PICKED_UP', 'IN_TRANSIT', 'DELIVERED', 'FAILED'].map((st) => (
                  <button
                    key={st}
                    onClick={() => updateStatus(d.id, st)}
                    className="px-3 py-1.5 rounded-lg bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-200 hover:bg-brand-600 hover:text-white dark:hover:bg-brand-600 text-xs font-semibold transition-colors"
                  >
                    {st}
                  </button>
                ))}
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
