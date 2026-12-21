import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { ShoppingCart, Store, CheckCircle2 } from 'lucide-react';
import api from '../../services/api';
import { useCart } from '../../context/CartContext';
import { useAuth } from '../../context/AuthContext';

export default function ProductDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { addToCart } = useCart();
  const { user } = useAuth();
  const [product, setProduct] = useState(null);
  const [qty, setQty] = useState(1);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');

  useEffect(() => {
    api.get(`/products/${id}`)
      .then((res) => setProduct(res.data.data))
      .catch(() => setProduct(null))
      .finally(() => setLoading(false));
  }, [id]);

  if (loading) return <div className="max-w-5xl mx-auto p-10 text-slate-500 dark:text-slate-400">Loading product...</div>;
  if (!product) return <div className="max-w-5xl mx-auto p-10 text-slate-500 dark:text-slate-400">Product not found.</div>;

  const handleAdd = async () => {
    if (!user) {
      navigate('/login');
      return;
    }
    await addToCart(product.id, qty);
    setMessage('Added to cart!');
    setTimeout(() => setMessage(''), 2500);
  };

  const mainImg = product.images?.[0]?.imageUrl;

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      <div className="bg-white dark:bg-slate-900 rounded-3xl border border-slate-200 dark:border-slate-800 p-6 md:p-10 grid md:grid-cols-2 gap-10 shadow-sm">
        <div className="aspect-square rounded-2xl bg-slate-100 dark:bg-slate-800 overflow-hidden flex items-center justify-center">
          {mainImg ? (
            <img src={mainImg} alt={product.name} className="w-full h-full object-cover hover:scale-105 transition-transform duration-300" />
          ) : (
            <span className="text-slate-400 dark:text-slate-500">No Image Available</span>
          )}
        </div>

        <div className="flex flex-col justify-between">
          <div>
            <div className="flex items-center gap-2 text-sm text-brand-600 dark:text-brand-400 font-semibold">
              <Store className="w-4 h-4" />
              <span>{product.storeName}</span>
            </div>
            <h1 className="mt-2 text-3xl font-extrabold text-slate-900 dark:text-white">{product.name}</h1>
            <p className="mt-4 text-3xl font-bold text-slate-900 dark:text-white">
              {Number(product.price).toLocaleString()} ETB
            </p>
            <p className="mt-4 text-slate-600 dark:text-slate-300 leading-relaxed">{product.description}</p>
            <p className="mt-4 text-sm text-slate-500 dark:text-slate-400">
              In Stock: <span className="font-semibold text-slate-800 dark:text-slate-200">{product.quantityAvailable}</span>
            </p>
          </div>

          <div className="mt-8 space-y-3">
            <div className="flex items-center gap-3">
              <input
                type="number"
                min={1}
                max={product.quantityAvailable || 1}
                value={qty}
                onChange={(e) => setQty(Number(e.target.value))}
                className="w-20 px-3 py-2.5 rounded-xl border border-slate-300 dark:border-slate-700 bg-white dark:bg-slate-800 text-slate-900 dark:text-white text-center font-semibold"
              />
              <button
                onClick={handleAdd}
                disabled={product.quantityAvailable <= 0}
                className="flex-1 py-3 px-6 rounded-xl bg-brand-600 hover:bg-brand-700 active:scale-[0.98] disabled:bg-slate-300 dark:disabled:bg-slate-700 text-white font-semibold flex items-center justify-center gap-2 transition-all"
              >
                <ShoppingCart className="w-5 h-5" /> Add to Cart
              </button>
            </div>
            {message && (
              <div className="flex items-center gap-2 text-sm text-emerald-600 dark:text-emerald-400 font-medium animate-fade-in">
                <CheckCircle2 className="w-4 h-4" /> {message}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
