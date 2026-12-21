import { Routes, Route } from 'react-router-dom';
import PublicLayout from '../layouts/PublicLayout';
import ProtectedRoute from './ProtectedRoute';
import RoleBasedRoute from './RoleBasedRoute';

import Home from '../pages/public/Home';
import Products from '../pages/public/Products';
import ProductDetails from '../pages/public/ProductDetails';
import Stores from '../pages/public/Stores';

import Login from '../pages/auth/Login';
import CustomerRegister from '../pages/auth/CustomerRegister';
import SellerRegister from '../pages/auth/SellerRegister';

import Cart from '../pages/customer/Cart';
import Checkout from '../pages/customer/Checkout';
import CustomerDashboard from '../pages/customer/CustomerDashboard';

import SellerDashboard from '../pages/seller/SellerDashboard';
import DeliveryDashboard from '../pages/delivery/DeliveryDashboard';
import AdminDashboard from '../pages/admin/AdminDashboard';

export default function AppRoutes() {
  return (
    <Routes>
      <Route element={<PublicLayout />}>
        <Route path="/" element={<Home />} />
        <Route path="/products" element={<Products />} />
        <Route path="/products/:id" element={<ProductDetails />} />
        <Route path="/stores" element={<Stores />} />
        <Route path="/stores/:id" element={<Products />} />

        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<CustomerRegister />} />
        <Route path="/register/seller" element={<SellerRegister />} />

        <Route
          path="/cart"
          element={
            <ProtectedRoute>
              <Cart />
            </ProtectedRoute>
          }
        />
        <Route
          path="/checkout"
          element={
            <ProtectedRoute>
              <Checkout />
            </ProtectedRoute>
          }
        />
        <Route
          path="/customer"
          element={
            <RoleBasedRoute allowedRoles={['CUSTOMER']}>
              <CustomerDashboard />
            </RoleBasedRoute>
          }
        />
        <Route
          path="/seller"
          element={
            <RoleBasedRoute allowedRoles={['SELLER']}>
              <SellerDashboard />
            </RoleBasedRoute>
          }
        />
        <Route
          path="/delivery"
          element={
            <RoleBasedRoute allowedRoles={['DELIVERY_PERSON']}>
              <DeliveryDashboard />
            </RoleBasedRoute>
          }
        />
        <Route
          path="/admin"
          element={
            <RoleBasedRoute allowedRoles={['ADMIN']}>
              <AdminDashboard />
            </RoleBasedRoute>
          }
        />
      </Route>
    </Routes>
  );
}
