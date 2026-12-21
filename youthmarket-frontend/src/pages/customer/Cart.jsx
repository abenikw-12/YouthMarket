import { Link, useNavigate } from 'react-router-dom';
import { Trash2, ShoppingBag, ArrowRight } from 'lucide-react';
import { useCart } from '../../context/CartContext';

export default function Cart() {
  const { cart, updateQuantity, removeItem } = useCart();
  const navigate = useNavigate();

  if (!cart.items || cart.items.length === 0) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-16 text-center">
        <ShoppingBag className="w-14 h-14 text-slate-300 dark:text-slate-700 mx-auto mb-4" />
        <h2 className="text-2xl font-bold text-slate-900 dark:text-white">Your cart is empty</h2>
        <p className="text-slate-500 dark:text-slate-400 mt-1">Browse products from Addis Ababa sellers to get started.</p>
        <Link
          to="/products"
          className="mt-6 inline-block px-6 py-3 rounded-xl bg-brand-600 text-white font-semibold hover:bg-brand-700 transition-colors"
        >
          Browse Products
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <h1 className="text-3xl font-bold text-slate-900 dark:text-white mb-8">Shopping Cart</h1>
      <div className="grid lg:grid-cols-3 gap-8">
        <div className="lg:col-span-2 space-y-4">
          {cart.items.map((item) => (
            <div key={item.id} className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-4 flex items-center justify-between gap-4 shadow-sm">
              <div>
                <p className="text-xs text-brand-600 dark:text-brand-400 font-semibold">{item.storeName}</p>
                <h3 className="font-bold text-slate-900 dark:text-white">{item.productName}</h3>
                <p className="text-sm text-slate-500 dark:text-slate-400">{Number(item.unitPrice).toLocaleString()} ETB each</p>
              </div>
              <div className="flex items-center gap-3">
                <input
                  type="number"
                  min={1}
                  value={item.quantity}
                  onChange={(e) => updateQuantity(item.id, Number(e.target.value))}
                  className="w-16 px-2 py-1.5 rounded-lg border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white text-center text-sm"
                />
                <span className="font-bold text-slate-900 dark:text-white w-28 text-right">
                  {Number(item.lineTotal).toLocaleString()} ETB
                </span>
                <button onClick={() => removeItem(item.id)} className="text-slate-400 hover:text-rose-600 dark:hover:text-rose-400 transition-colors">
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))}
        </div>

        <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-6 h-fit shadow-sm">
          <h2 className="text-lg font-bold text-slate-900 dark:text-white mb-4">Order Summary</h2>
          <div className="flex justify-between text-sm text-slate-600 dark:text-slate-300 mb-2">
            <span>Items ({cart.totalItems})</span>
            <span>{Number(cart.subtotal).toLocaleString()} ETB</span>
          </div>
          <p className="text-xs text-slate-400 dark:text-slate-500 mb-6">
            Delivery fees are calculated per seller at checkout.
          </p>
          <button
            onClick={() => navigate('/checkout')}
            className="w-full py-3 rounded-xl bg-brand-600 hover:bg-brand-700 active:scale-[0.98] text-white font-semibold flex items-center justify-center gap-2 transition-all"
          >
            Proceed to Checkout <ArrowRight className="w-4 h-4" />
          </button>
        </div>
      </div>
    </div>
  );
}
