import { Link, useNavigate } from 'react-router-dom';
import { ShoppingCart, Search, Store, User, LogOut, Menu, X, Sun, Moon } from 'lucide-react';
import { useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { useCart } from '../../context/CartContext';
import { useTheme } from '../../context/ThemeContext';

export default function Navbar() {
  const { user, logout, hasRole } = useAuth();
  const { cart } = useCart();
  const { theme, toggleTheme } = useTheme();
  const [query, setQuery] = useState('');
  const [mobileOpen, setMobileOpen] = useState(false);
  const navigate = useNavigate();

  const handleSearch = (e) => {
    e.preventDefault();
    if (query.trim()) {
      navigate(`/products?q=${encodeURIComponent(query.trim())}`);
      setMobileOpen(false);
    }
  };

  const getDashboardPath = () => {
    if (hasRole('ADMIN')) return '/admin';
    if (hasRole('SELLER')) return '/seller';
    if (hasRole('DELIVERY_PERSON')) return '/delivery';
    return '/customer';
  };

  return (
    <header className="sticky top-0 z-40 bg-white/90 dark:bg-slate-900/90 backdrop-blur-md border-b border-slate-200 dark:border-slate-800 transition-colors">
      <div className="bg-brand-700 dark:bg-brand-800 text-white text-xs py-1.5 px-4 text-center font-medium">
        Addis Ababa&apos;s Multi-Vendor Marketplace — Fast Local Delivery &amp; Secure Chapa Payments
      </div>

      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between gap-4">
        <Link to="/" className="flex items-center gap-2.5 shrink-0 group">
          <div className="w-9 h-9 rounded-xl bg-brand-600 text-white flex items-center justify-center font-extrabold text-lg shadow-sm group-hover:scale-105 transition-transform">
            Y
          </div>
          <span className="text-xl font-extrabold tracking-tight text-slate-900 dark:text-white">
            Youth<span className="text-brand-600 dark:text-brand-400">Market</span>
          </span>
        </Link>

        <form onSubmit={handleSearch} className="hidden md:flex flex-1 max-w-xl relative">
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search shoes, electronics, fashion in Addis Ababa..."
            className="w-full pl-4 pr-10 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 placeholder-slate-400 text-sm focus:outline-none focus:ring-2 focus:ring-brand-500 transition"
          />
          <button type="submit" className="absolute right-3 top-2.5 text-slate-400 hover:text-brand-600 dark:hover:text-brand-400">
            <Search className="w-4 h-4" />
          </button>
        </form>

        <nav className="hidden md:flex items-center gap-4 text-sm font-medium text-slate-700 dark:text-slate-300">
          <Link to="/products" className="hover:text-brand-600 dark:hover:text-brand-400 transition-colors">
            Products
          </Link>
          <Link to="/stores" className="hover:text-brand-600 dark:hover:text-brand-400 flex items-center gap-1 transition-colors">
            <Store className="w-4 h-4" /> Stores
          </Link>

          <button
            onClick={toggleTheme}
            aria-label="Toggle dark mode"
            className="p-2 rounded-xl bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-200 hover:bg-slate-200 dark:hover:bg-slate-700 transition-colors"
            title={theme === 'dark' ? 'Switch to Light Mode' : 'Switch to Dark Mode'}
          >
            {theme === 'dark' ? <Sun className="w-4 h-4 text-amber-400" /> : <Moon className="w-4 h-4" />}
          </button>

          <Link to="/cart" className="relative p-2 rounded-xl hover:bg-slate-100 dark:hover:bg-slate-800 hover:text-brand-600 dark:hover:text-brand-400 transition-colors">
            <ShoppingCart className="w-5 h-5" />
            {cart.totalItems > 0 && (
              <span className="absolute -top-0.5 -right-0.5 bg-brand-600 text-white text-[10px] font-bold px-1.5 py-0.5 rounded-full">
                {cart.totalItems}
              </span>
            )}
          </Link>

          {user ? (
            <div className="flex items-center gap-2">
              <Link
                to={getDashboardPath()}
                className="px-3 py-1.5 rounded-xl bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-800 dark:text-slate-100 flex items-center gap-1.5 transition-colors"
              >
                <User className="w-4 h-4" />
                <span>{user.fullName.split(' ')[0]}</span>
              </Link>
              <button
                onClick={() => { logout(); navigate('/'); }}
                className="p-2 rounded-xl text-slate-500 dark:text-slate-400 hover:text-rose-600 dark:hover:text-rose-400 hover:bg-slate-100 dark:hover:bg-slate-800 transition-colors"
                title="Logout"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          ) : (
            <div className="flex items-center gap-2">
              <Link to="/login" className="px-3 py-1.5 rounded-xl hover:bg-slate-100 dark:hover:bg-slate-800 transition-colors">
                Login
              </Link>
              <Link to="/register" className="px-4 py-1.5 rounded-xl bg-brand-600 text-white hover:bg-brand-700 active:scale-[0.98] transition-all">
                Sign Up
              </Link>
            </div>
          )}
        </nav>

        <div className="flex md:hidden items-center gap-2">
          <button
            onClick={toggleTheme}
            aria-label="Toggle dark mode"
            className="p-2 rounded-xl bg-slate-100 dark:bg-slate-800 text-slate-700 dark:text-slate-200"
          >
            {theme === 'dark' ? <Sun className="w-4 h-4 text-amber-400" /> : <Moon className="w-4 h-4" />}
          </button>
          <button className="p-2 text-slate-600 dark:text-slate-300" onClick={() => setMobileOpen(!mobileOpen)}>
            {mobileOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
          </button>
        </div>
      </div>

      {mobileOpen && (
        <div className="md:hidden border-t border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 px-4 py-3 space-y-2 text-sm animate-fade-in">
          <form onSubmit={handleSearch} className="relative mb-2">
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Search products..."
              className="w-full pl-3 pr-9 py-2 rounded-xl border border-slate-300 dark:border-slate-700 bg-slate-50 dark:bg-slate-800 text-slate-900 dark:text-slate-100 text-sm"
            />
            <button type="submit" className="absolute right-3 top-2.5 text-slate-400">
              <Search className="w-4 h-4" />
            </button>
          </form>
          <Link to="/products" className="block py-1.5 text-slate-700 dark:text-slate-200" onClick={() => setMobileOpen(false)}>Products</Link>
          <Link to="/stores" className="block py-1.5 text-slate-700 dark:text-slate-200" onClick={() => setMobileOpen(false)}>Stores</Link>
          <Link to="/cart" className="block py-1.5 text-slate-700 dark:text-slate-200" onClick={() => setMobileOpen(false)}>Cart ({cart.totalItems})</Link>
          {user ? (
            <>
              <Link to={getDashboardPath()} className="block py-1.5 font-semibold text-brand-600 dark:text-brand-400" onClick={() => setMobileOpen(false)}>
                Dashboard
              </Link>
              <button onClick={() => { logout(); setMobileOpen(false); navigate('/'); }} className="block py-1.5 text-rose-600 dark:text-rose-400">
                Logout
              </button>
            </>
          ) : (
            <>
              <Link to="/login" className="block py-1.5 text-slate-700 dark:text-slate-200" onClick={() => setMobileOpen(false)}>Login</Link>
              <Link to="/register" className="block py-1.5 font-semibold text-brand-600 dark:text-brand-400" onClick={() => setMobileOpen(false)}>Sign Up</Link>
            </>
          )}
        </div>
      )}
    </header>
  );
}
