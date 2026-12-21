import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, ShieldCheck, Truck, CreditCard, Store } from 'lucide-react';
import api from '../../services/api';
import ProductCard from '../../components/products/ProductCard';

export default function Home() {
  const [products, setProducts] = useState([]);
  const [stores, setStores] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      api.get('/products').catch(() => ({ data: { data: [] } })),
      api.get('/stores').catch(() => ({ data: { data: [] } })),
      api.get('/categories').catch(() => ({ data: { data: [] } })),
    ]).then(([pRes, sRes, cRes]) => {
      setProducts(pRes.data.data || []);
      setStores(sRes.data.data || []);
      setCategories(cRes.data.data || []);
      setLoading(false);
    });
  }, []);

  return (
    <div>
      {/* Hero Section */}
      <section className="bg-gradient-to-br from-brand-900 via-brand-800 to-slate-900 text-white">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16 md:py-24 grid md:grid-cols-2 gap-10 items-center">
          <div>
            <span className="inline-block px-3 py-1 rounded-full bg-brand-700/60 border border-brand-500/40 text-brand-200 text-xs font-semibold mb-4">
              Addis Ababa&apos;s Multi-Vendor Marketplace
            </span>
            <h1 className="text-4xl md:text-5xl font-extrabold tracking-tight leading-tight">
              Shop Local. <span className="text-brand-400">Support Youth</span> Entrepreneurs.
            </h1>
            <p className="mt-4 text-slate-300 text-lg max-w-xl">
              Discover electronics, fashion, handmade goods, and essentials from verified Addis Ababa sellers — all in one checkout with Chapa.
            </p>
            <div className="mt-8 flex flex-wrap gap-4">
              <Link
                to="/products"
                className="px-6 py-3 rounded-xl bg-brand-500 hover:bg-brand-600 active:scale-[0.98] text-white font-semibold flex items-center gap-2 transition-all shadow-lg shadow-brand-900/30"
              >
                Explore Products <ArrowRight className="w-4 h-4" />
              </Link>
              <Link
                to="/register/seller"
                className="px-6 py-3 rounded-xl bg-white/10 hover:bg-white/20 text-white font-semibold transition-all"
              >
                Open Your Store
              </Link>
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="bg-white/10 backdrop-blur rounded-2xl p-5 border border-white/10 hover:bg-white/15 transition">
              <ShieldCheck className="w-8 h-8 text-brand-400 mb-3" />
              <h3 className="font-bold">Verified Sellers</h3>
              <p className="text-xs text-slate-300 mt-1">Every seller is reviewed and approved by YouthMarket admins.</p>
            </div>
            <div className="bg-white/10 backdrop-blur rounded-2xl p-5 border border-white/10 hover:bg-white/15 transition">
              <CreditCard className="w-8 h-8 text-amber-400 mb-3" />
              <h3 className="font-bold">Chapa Checkout</h3>
              <p className="text-xs text-slate-300 mt-1">Pay securely with Telebirr, CBE Birr, or cards via Chapa.</p>
            </div>
            <div className="bg-white/10 backdrop-blur rounded-2xl p-5 border border-white/10 col-span-2 hover:bg-white/15 transition">
              <Truck className="w-8 h-8 text-sky-400 mb-3" />
              <h3 className="font-bold">Independent Seller Deliveries</h3>
              <p className="text-xs text-slate-300 mt-1">Buy from multiple stores in one cart and track each delivery separately.</p>
            </div>
          </div>
        </div>
      </section>

      {/* Categories */}
      {categories.length > 0 && (
        <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
          <div className="flex items-center justify-between mb-6">
            <h2 className="text-2xl font-bold text-slate-900 dark:text-white">Browse Categories</h2>
            <Link to="/products" className="text-sm font-semibold text-brand-600 dark:text-brand-400 hover:underline">View all</Link>
          </div>
          <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-6 gap-4">
            {categories.slice(0, 6).map((cat) => (
              <Link
                key={cat.id}
                to={`/products?categoryId=${cat.id}`}
                className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-4 text-center hover:border-brand-500 dark:hover:border-brand-400 hover:shadow-md transition-all"
              >
                <p className="font-semibold text-slate-800 dark:text-slate-200 text-sm">{cat.name}</p>
              </Link>
            ))}
          </div>
        </section>
      )}

      {/* Featured Products */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-bold text-slate-900 dark:text-white">Featured Products</h2>
          <Link to="/products" className="text-sm font-semibold text-brand-600 dark:text-brand-400 hover:underline">See all products</Link>
        </div>
        {loading ? (
          <div className="grid grid-cols-2 md:grid-cols-4 gap-6">
            {[1, 2, 3, 4].map((n) => (
              <div key={n} className="h-72 bg-slate-200 dark:bg-slate-800 rounded-2xl animate-pulse" />
            ))}
          </div>
        ) : products.length === 0 ? (
          <div className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-10 text-center text-slate-500 dark:text-slate-400">
            No products listed yet. Sellers can add products once approved!
          </div>
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-4 gap-6">
            {products.slice(0, 8).map((p) => (
              <ProductCard key={p.id} product={p} />
            ))}
          </div>
        )}
      </section>

      {/* Popular Stores */}
      {stores.length > 0 && (
        <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
          <div className="flex items-center justify-between mb-6">
            <h2 className="text-2xl font-bold text-slate-900 dark:text-white">Popular Stores</h2>
            <Link to="/stores" className="text-sm font-semibold text-brand-600 dark:text-brand-400 hover:underline">All stores</Link>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-6">
            {stores.slice(0, 6).map((s) => (
              <Link
                key={s.id}
                to={`/stores/${s.id}`}
                className="bg-white dark:bg-slate-900 rounded-2xl border border-slate-200 dark:border-slate-800 p-5 hover:shadow-lg transition-all flex items-center gap-4"
              >
                <div className="w-14 h-14 rounded-xl bg-brand-50 dark:bg-brand-950/60 text-brand-600 dark:text-brand-400 flex items-center justify-center shrink-0">
                  <Store className="w-7 h-7" />
                </div>
                <div>
                  <h3 className="font-bold text-slate-900 dark:text-white">{s.name}</h3>
                  <p className="text-xs text-slate-500 dark:text-slate-400">{s.city}{s.subCity ? `, ${s.subCity}` : ''}</p>
                  <p className="text-xs text-brand-600 dark:text-brand-400 font-medium mt-1">
                    Delivery: {Number(s.defaultDeliveryFee).toLocaleString()} ETB
                  </p>
                </div>
              </Link>
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
