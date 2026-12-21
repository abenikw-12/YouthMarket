import { Link } from 'react-router-dom';

export default function Footer() {
  return (
    <footer className="bg-slate-900 dark:bg-slate-950 text-slate-300 border-t border-slate-800 mt-16">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-12 grid grid-cols-1 md:grid-cols-4 gap-8">
        <div>
          <h3 className="text-white font-extrabold text-lg">
            Youth<span className="text-brand-400">Market</span>
          </h3>
          <p className="mt-2 text-sm text-slate-400">
            Empowering young entrepreneurs and local businesses across Addis Ababa with a modern multi-vendor marketplace.
          </p>
        </div>
        <div>
          <h4 className="text-white font-semibold text-sm mb-3">Marketplace</h4>
          <ul className="space-y-2 text-sm">
            <li><Link to="/products" className="hover:text-white transition-colors">All Products</Link></li>
            <li><Link to="/stores" className="hover:text-white transition-colors">Verified Stores</Link></li>
            <li><Link to="/cart" className="hover:text-white transition-colors">Shopping Cart</Link></li>
          </ul>
        </div>
        <div>
          <h4 className="text-white font-semibold text-sm mb-3">Sell &amp; Deliver</h4>
          <ul className="space-y-2 text-sm">
            <li><Link to="/register/seller" className="hover:text-white transition-colors">Become a Seller</Link></li>
            <li><Link to="/login" className="hover:text-white transition-colors">Seller Dashboard</Link></li>
            <li><Link to="/login" className="hover:text-white transition-colors">Delivery Portal</Link></li>
          </ul>
        </div>
        <div>
          <h4 className="text-white font-semibold text-sm mb-3">Payments &amp; Trust</h4>
          <p className="text-sm text-slate-400">
            Payments powered by Chapa. Transparent 2% platform commission on product sales.
          </p>
        </div>
      </div>
      <div className="border-t border-slate-800 py-4 text-center text-xs text-slate-500">
        &copy; {new Date().getFullYear()} YouthMarket Ethiopia. All rights reserved.
      </div>
    </footer>
  );
}
