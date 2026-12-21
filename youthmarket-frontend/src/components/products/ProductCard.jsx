import { Link } from 'react-router-dom';
import { ShoppingCart, Star, Store } from 'lucide-react';
import { useCart } from '../../context/CartContext';
import { useAuth } from '../../context/AuthContext';
import { useState } from 'react';

export default function ProductCard({ product }) {
  const { addToCart } = useCart();
  const { user } = useAuth();
  const [adding, setAdding] = useState(false);

  const primaryImg = product.images?.find((i) => i.primary)?.imageUrl || product.images?.[0]?.imageUrl;

  const handleAdd = async (e) => {
    e.preventDefault();
    if (!user) {
      window.location.href = '/login';
      return;
    }
    try {
      setAdding(true);
      await addToCart(product.id, 1);
    } finally {
      setAdding(false);
    }
  };

  return (
    <Link
      to={`/products/${product.id}`}
      className="group bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 overflow-hidden hover:shadow-xl hover:-translate-y-0.5 transition-all duration-200 flex flex-col"
    >
      <div className="aspect-square bg-slate-100 dark:bg-slate-800 relative overflow-hidden">
        {primaryImg ? (
          <img
            src={primaryImg}
            alt={product.name}
            className="w-full h-full object-cover group-hover:scale-105 transition-transform duration-300"
          />
        ) : (
          <div className="w-full h-full flex items-center justify-center text-slate-400 dark:text-slate-500 text-sm">
            No Image
          </div>
        )}
        {product.quantityAvailable <= 0 && (
          <span className="absolute top-2.5 left-2.5 bg-rose-600 text-white text-xs font-semibold px-2.5 py-0.5 rounded-full shadow">
            Out of Stock
          </span>
        )}
      </div>

      <div className="p-4 flex-1 flex flex-col justify-between">
        <div>
          <div className="flex items-center gap-1.5 text-xs text-slate-500 dark:text-slate-400 mb-1">
            <Store className="w-3.5 h-3.5 text-brand-600 dark:text-brand-400" />
            <span className="truncate">{product.storeName}</span>
          </div>
          <h3 className="font-semibold text-slate-900 dark:text-slate-100 line-clamp-2 group-hover:text-brand-600 dark:group-hover:text-brand-400 transition-colors">
            {product.name}
          </h3>
        </div>

        <div className="mt-3">
          <div className="flex items-center justify-between">
            <div>
              <span className="text-lg font-bold text-slate-900 dark:text-white">
                {Number(product.price).toLocaleString()} ETB
              </span>
              {product.compareAtPrice && (
                <span className="ml-2 text-xs text-slate-400 line-through">
                  {Number(product.compareAtPrice).toLocaleString()} ETB
                </span>
              )}
            </div>
            <div className="flex items-center gap-0.5 text-xs text-amber-500 font-medium">
              <Star className="w-3.5 h-3.5 fill-amber-400" />
              <span>{Number(product.ratingAvg || 0).toFixed(1)}</span>
            </div>
          </div>

          <button
            onClick={handleAdd}
            disabled={adding || product.quantityAvailable <= 0}
            className="mt-3 w-full py-2 px-3 rounded-xl bg-brand-600 hover:bg-brand-700 active:scale-[0.98] disabled:bg-slate-300 dark:disabled:bg-slate-700 text-white text-sm font-semibold flex items-center justify-center gap-1.5 transition-all"
          >
            <ShoppingCart className="w-4 h-4" />
            {adding ? 'Adding...' : 'Add to Cart'}
          </button>
        </div>
      </div>
    </Link>
  );
}
