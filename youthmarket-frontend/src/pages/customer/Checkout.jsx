import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../../services/api';
import { useCart } from '../../context/CartContext';

export default function Checkout() {
  const { cart, fetchCart } = useCart();
  const navigate = useNavigate();
  const [addresses, setAddresses] = useState([]);
  const [selectedAddressId, setSelectedAddressId] = useState('');
  const [newAddress, setNewAddress] = useState({
    label: 'Home',
    recipientName: '',
    phone: '',
    subCity: 'Bole',
    streetAddress: '',
    deliveryInstructions: '',
  });
  const [showNewAddress, setShowNewAddress] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/addresses').then((res) => {
      const list = res.data.data || [];
      setAddresses(list);
      if (list.length > 0) setSelectedAddressId(list[0].id);
      else setShowNewAddress(true);
    });
  }, []);

  const handleSaveAddress = async (e) => {
    e.preventDefault();
    const res = await api.post('/addresses', newAddress);
    const saved = res.data.data;
    setAddresses([saved, ...addresses]);
    setSelectedAddressId(saved.id);
    setShowNewAddress(false);
  };

  const handlePlaceOrderAndPay = async () => {
    if (!selectedAddressId) {
      setError('Please select or add a delivery address.');
      return;
    }
    setError('');
    try {
      setLoading(true);
      const orderRes = await api.post('/orders', { addressId: selectedAddressId });
      const order = orderRes.data.data;
      await fetchCart();

      const payRes = await api.post('/payments/chapa/initialize', { orderId: order.id });
      const checkoutUrl = payRes.data.data.checkoutUrl;
      if (checkoutUrl) {
        window.location.href = checkoutUrl;
      } else {
        navigate('/customer');
      }
    } catch (err) {
      setError(err.response?.data?.message || 'Checkout failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-4 py-10">
      <h1 className="text-3xl font-bold text-slate-900 dark:text-white mb-6">Checkout</h1>
      {error && <div className="mb-4 p-3 rounded-xl bg-rose-50 dark:bg-rose-950/50 text-rose-700 dark:text-rose-300 text-sm">{error}</div>}

      <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 mb-6 shadow-sm">
        <div className="flex items-center justify-between mb-4">
          <h2 className="text-lg font-bold text-slate-900 dark:text-white">Delivery Address (Addis Ababa)</h2>
          <button
            onClick={() => setShowNewAddress(!showNewAddress)}
            className="text-sm font-semibold text-brand-600 dark:text-brand-400 hover:underline"
          >
            {showNewAddress ? 'Cancel' : '+ Add New Address'}
          </button>
        </div>

        {showNewAddress ? (
          <form onSubmit={handleSaveAddress} className="space-y-3">
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <input
                type="text"
                placeholder="Recipient Name"
                required
                value={newAddress.recipientName}
                onChange={(e) => setNewAddress({ ...newAddress, recipientName: e.target.value })}
                className="px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white text-sm"
              />
              <input
                type="tel"
                placeholder="Phone (+251...)"
                required
                value={newAddress.phone}
                onChange={(e) => setNewAddress({ ...newAddress, phone: e.target.value })}
                className="px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white text-sm"
              />
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              <input
                type="text"
                placeholder="Sub-City (e.g. Bole, Kirkos)"
                required
                value={newAddress.subCity}
                onChange={(e) => setNewAddress({ ...newAddress, subCity: e.target.value })}
                className="px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white text-sm"
              />
              <input
                type="text"
                placeholder="Street / Landmark"
                required
                value={newAddress.streetAddress}
                onChange={(e) => setNewAddress({ ...newAddress, streetAddress: e.target.value })}
                className="px-3 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white text-sm"
              />
            </div>
            <button type="submit" className="px-4 py-2 rounded-xl bg-slate-900 dark:bg-brand-600 text-white text-sm font-semibold">
              Save Address
            </button>
          </form>
        ) : (
          <div className="space-y-2">
            {addresses.map((addr) => (
              <label
                key={addr.id}
                className={`block p-3 rounded-xl border cursor-pointer transition-colors ${
                  selectedAddressId === addr.id
                    ? 'border-brand-600 bg-brand-50/40 dark:bg-brand-950/30'
                    : 'border-slate-200 dark:border-slate-700'
                }`}
              >
                <input
                  type="radio"
                  name="address"
                  checked={selectedAddressId === addr.id}
                  onChange={() => setSelectedAddressId(addr.id)}
                  className="mr-2"
                />
                <span className="font-semibold text-slate-900 dark:text-white">{addr.recipientName}</span> — {addr.subCity}, {addr.streetAddress} ({addr.phone})
              </label>
            ))}
          </div>
        )}
      </div>

      <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 shadow-sm">
        <h2 className="text-lg font-bold text-slate-900 dark:text-white mb-3">Payment via Chapa</h2>
        <p className="text-sm text-slate-500 dark:text-slate-400 mb-4">
          Subtotal: <span className="font-bold text-slate-900 dark:text-white">{Number(cart.subtotal).toLocaleString()} ETB</span> (+ per-seller delivery fees)
        </p>
        <button
          onClick={handlePlaceOrderAndPay}
          disabled={loading}
          className="w-full py-3 rounded-xl bg-brand-600 hover:bg-brand-700 active:scale-[0.98] text-white font-semibold transition-all"
        >
          {loading ? 'Processing...' : 'Pay with Chapa'}
        </button>
      </div>
    </div>
  );
}
