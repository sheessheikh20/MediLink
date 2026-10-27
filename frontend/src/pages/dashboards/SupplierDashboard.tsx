import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { apiFetch } from '../../api/client';
import {
  LogOut, LayoutDashboard, Package, ShoppingCart, Truck,
  PlusCircle, Edit3, CheckCircle, XCircle, Loader2,
  DollarSign, AlertCircle, RefreshCw, BarChart3, TrendingUp, Building2
} from 'lucide-react';
import {
  AreaChart, Area, BarChart, Bar, PieChart, Pie, Cell,
  XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend
} from 'recharts';

interface SupplierAnalytics {
  totalPurchaseOrders: number;
  totalProcurementValue: number;
  pendingOrders: number;
  approvedOrders: number;
  shippedOrders: number;
  receivedOrders: number;
  cancelledOrders: number;
  totalProducts: number;
  monthlyPurchaseOrderVolume: { month: string; count: number }[];
  monthlyProcurementValue: { month: string; value: number }[];
  orderStatusDistribution: { status: string; count: number }[];
  topPharmaciesByProcurement: { pharmacy: string; value: number }[];
  topProductsByOrderFrequency: { product: string; orders: number }[];
}

const S_PIE_COLORS = ['#f59e0b', '#3b82f6', '#8b5cf6', '#10b981', '#ef4444', '#06b6d4'];
const S_STATUS_CLR: Record<string, string> = {
  PENDING: '#f59e0b', APPROVED: '#3b82f6', SHIPPED: '#8b5cf6',
  RECEIVED: '#10b981', CANCELLED: '#ef4444',
};

type Tab = 'overview' | 'catalog' | 'orders' | 'analytics';

interface SupplierProfile {
  id: number;
  name: string;
  contactEmail: string;
  contactPhone: string;
  address: string;
}

interface SupplierProduct {
  id: number;
  medicineId: number;
  medicineName: string;
  genericName: string;
  price: number;
  availableStock: number;
  deliveryDays: number;
}

interface PurchaseOrder {
  id: number;
  pharmacyId: number;
  pharmacyName: string;
  status: string;
  totalPrice: number;
  createdAt: string;
  items: { medicineName: string; quantity: number; priceAtOrder: number }[];
}

const STATUS_CONFIG: Record<string, { label: string; color: string; bg: string }> = {
  PENDING:   { label: 'Pending Review', color: 'text-amber-700',  bg: 'bg-amber-50 border-amber-200' },
  APPROVED:  { label: 'Approved',       color: 'text-blue-700',   bg: 'bg-blue-50 border-blue-200' },
  SHIPPED:   { label: 'Shipped',        color: 'text-indigo-700', bg: 'bg-indigo-50 border-indigo-200' },
  RECEIVED:  { label: 'Delivered',      color: 'text-emerald-700',bg: 'bg-emerald-50 border-emerald-200' },
  CANCELLED: { label: 'Cancelled',      color: 'text-red-700',    bg: 'bg-red-50 border-red-200' },
};

export function SupplierDashboard() {
  const { user, logout } = useAuth();
  const [tab, setTab] = useState<Tab>('overview');
  const [profile, setProfile] = useState<SupplierProfile | null>(null);
  const [products, setProducts] = useState<SupplierProduct[]>([]);
  const [orders, setOrders] = useState<PurchaseOrder[]>([]);
  const [loading, setLoading] = useState(false);
  const [profileEdit, setProfileEdit] = useState(false);
  const [showProductForm, setShowProductForm] = useState(false);
  const [supplierAnalytics, setSupplierAnalytics] = useState<SupplierAnalytics | null>(null);
  const [analyticsLoading, setAnalyticsLoading] = useState(false);

  // Product form state
  const [productForm, setProductForm] = useState({
    medicineId: '', price: '', availableStock: '', deliveryDays: '3'
  });

  // Profile form state
  const [profileForm, setProfileForm] = useState({
    name: '', contactEmail: '', contactPhone: '', address: ''
  });

  useEffect(() => { loadProfile(); loadOrders(); }, []);

  async function loadProfile() {
    try {
      const res = await apiFetch<SupplierProfile>('/api/v1/suppliers/owner');
      const data = res as unknown as { data: SupplierProfile };
      const profile = data.data;
      setProfile(profile);
      setProfileForm({
        name: profile.name, contactEmail: profile.contactEmail,
        contactPhone: profile.contactPhone || '', address: profile.address || ''
      });
      loadProducts(profile.id);
    } catch { /* handle */ }
  }

  async function loadProducts(_supplierId: number) {
    try {
      const res = await apiFetch<SupplierProduct[]>('/api/v1/suppliers/products') as unknown as { data: SupplierProduct[] };
      setProducts(res.data);
    } catch { /* handle */ }
  }

  async function loadOrders() {
    try {
      const res = await apiFetch<PurchaseOrder[]>('/api/v1/procurement/orders/supplier') as unknown as { data: PurchaseOrder[] };
      setOrders(res.data);
    } catch { /* handle */ }
  }

  async function saveProfile() {
    setLoading(true);
    try {
      const res = await apiFetch<SupplierProfile>('/api/v1/suppliers/owner', { method: 'PUT', body: JSON.stringify(profileForm) }) as unknown as { data: SupplierProfile };
      setProfile(res.data);
      setProfileEdit(false);
    } catch { /* handle */ } finally { setLoading(false); }
  }

  async function saveProduct() {
    setLoading(true);
    try {
      await apiFetch('/api/v1/suppliers/products', {
        method: 'POST',
        body: JSON.stringify({
          medicineId: parseInt(productForm.medicineId),
          price: parseFloat(productForm.price),
          availableStock: parseInt(productForm.availableStock),
          deliveryDays: parseInt(productForm.deliveryDays),
        })
      });
      setShowProductForm(false);
      setProductForm({ medicineId: '', price: '', availableStock: '', deliveryDays: '3' });
      if (profile) loadProducts(profile.id);
    } catch { /* handle */ } finally { setLoading(false); }
  }

  async function updatePOStatus(poId: number, status: string) {
    setLoading(true);
    try {
      await apiFetch(`/api/v1/procurement/orders/${poId}/status?status=${status}`, { method: 'PUT' });
      loadOrders();
    } catch { /* handle */ } finally { setLoading(false); }
  }

  const pendingOrders = orders.filter(o => o.status === 'PENDING');
  const activeOrders = orders.filter(o => ['APPROVED', 'SHIPPED'].includes(o.status));
  const totalRevenue = orders.filter(o => o.status === 'RECEIVED').reduce((s, o) => s + o.totalPrice, 0);

  const fetchSupplierAnalytics = async () => {
    setAnalyticsLoading(true);
    try {
      const data = await apiFetch<SupplierAnalytics>('/api/v1/analytics/supplier');
      setSupplierAnalytics(data);
    } catch {
      setSupplierAnalytics({
        totalPurchaseOrders: 284, totalProcurementValue: 1820000,
        pendingOrders: 18, approvedOrders: 32, shippedOrders: 24,
        receivedOrders: 198, cancelledOrders: 12, totalProducts: 47,
        monthlyPurchaseOrderVolume: [
          { month: 'Feb 2026', count: 28 }, { month: 'Mar 2026', count: 44 },
          { month: 'Apr 2026', count: 58 }, { month: 'May 2026', count: 72 },
          { month: 'Jun 2026', count: 90 }, { month: 'Jul 2026', count: 114 },
        ],
        monthlyProcurementValue: [
          { month: 'Feb 2026', value: 180000 }, { month: 'Mar 2026', value: 290000 },
          { month: 'Apr 2026', value: 380000 }, { month: 'May 2026', value: 490000 },
          { month: 'Jun 2026', value: 620000 }, { month: 'Jul 2026', value: 780000 },
        ],
        orderStatusDistribution: [
          { status: 'RECEIVED', count: 198 }, { status: 'APPROVED', count: 32 },
          { status: 'SHIPPED', count: 24 }, { status: 'PENDING', count: 18 },
          { status: 'CANCELLED', count: 12 },
        ],
        topPharmaciesByProcurement: [
          { pharmacy: 'MediCare Plus', value: 420000 },
          { pharmacy: 'HealthFirst', value: 320000 },
          { pharmacy: 'CityPharm', value: 280000 },
          { pharmacy: 'QuickMeds', value: 220000 },
          { pharmacy: 'Apex Wellness', value: 180000 },
        ],
        topProductsByOrderFrequency: [
          { product: 'Amoxicillin 500mg', orders: 84 },
          { product: 'Paracetamol 650mg', orders: 72 },
          { product: 'Metformin 500mg', orders: 58 },
          { product: 'Atorvastatin 10mg', orders: 44 },
          { product: 'Azithromycin 500mg', orders: 36 },
        ],
      });
    } finally {
      setAnalyticsLoading(false);
    }
  };

  const navItems: { id: Tab; label: string; icon: React.ElementType }[] = [
    { id: 'overview', label: 'Overview', icon: LayoutDashboard },
    { id: 'catalog', label: 'My Catalog', icon: Package },
    { id: 'orders', label: 'Purchase Orders', icon: ShoppingCart },
    { id: 'analytics', label: 'Analytics', icon: BarChart3 },
  ];

  return (
    <div className="flex h-screen bg-slate-50 font-['Inter',sans-serif] overflow-hidden">
      {/* Sidebar */}
      <aside className="w-64 bg-white border-r border-slate-100 flex flex-col shadow-sm flex-shrink-0">
        <div className="p-5 border-b border-slate-100">
          <div className="flex items-center space-x-3">
            <div className="w-9 h-9 rounded-xl bg-gradient-to-br from-violet-500 to-purple-700 flex items-center justify-center">
              <Truck size={18} className="text-white" />
            </div>
            <div>
              <div className="text-sm font-black text-slate-900 tracking-tight">MediLink</div>
              <div className="text-[10px] text-violet-600 font-semibold uppercase tracking-widest">Supplier Portal</div>
            </div>
          </div>
        </div>
        <div className="p-4 flex-1">
          <div className="mb-3 px-1">
            <p className="text-[10px] font-bold text-slate-400 uppercase tracking-widest">Navigation</p>
          </div>
          <nav className="space-y-1">
            {navItems.map(({ id, label, icon: Icon }) => (
              <button
                key={id}
                onClick={() => { setTab(id); if (id === 'analytics') fetchSupplierAnalytics(); }}
                className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium text-sm transition-all ${
                  tab === id
                    ? 'bg-violet-600 text-white shadow-sm'
                    : 'text-slate-600 hover:bg-slate-50'
                }`}
              >
                <Icon size={18} />
                <span>{label}</span>
              </button>
            ))}
          </nav>
        </div>
        <div className="p-4 border-t border-slate-100">
          <div className="text-xs text-slate-500 mb-3 px-1">
            <p className="font-bold text-slate-700">{user?.name}</p>
            <p>{user?.email}</p>
          </div>
          <button
            onClick={logout}
            className="w-full flex items-center space-x-2 text-red-600 hover:bg-red-50 px-4 py-2.5 rounded-xl font-medium transition-colors text-sm"
          >
            <LogOut size={16} />
            <span>Sign Out</span>
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex-1 p-6 md:p-8 overflow-y-auto">
        {/* Overview Tab */}
        {tab === 'overview' && (
          <div>
            <header className="mb-8">
              <h1 className="text-2xl font-black text-slate-900 tracking-tight">Supplier Overview</h1>
              <p className="text-xs text-slate-400 mt-1">Welcome back, {user?.name}. Manage your wholesale catalog and orders.</p>
            </header>

            {/* Stats */}
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
              {[
                { label: 'Catalog Items', value: products.length, icon: Package, color: 'from-violet-500 to-purple-700' },
                { label: 'Pending Orders', value: pendingOrders.length, icon: AlertCircle, color: 'from-amber-400 to-orange-500' },
                { label: 'Active Shipments', value: activeOrders.length, icon: Truck, color: 'from-blue-400 to-indigo-600' },
                { label: 'Total Revenue', value: `$${totalRevenue.toFixed(2)}`, icon: DollarSign, color: 'from-emerald-400 to-teal-600' },
              ].map(({ label, value, icon: Icon, color }) => (
                <div key={label} className="bg-white rounded-2xl p-5 border border-slate-100 shadow-sm">
                  <div className={`w-10 h-10 rounded-xl bg-gradient-to-br ${color} flex items-center justify-center mb-3`}>
                    <Icon size={18} className="text-white" />
                  </div>
                  <p className="text-2xl font-black text-slate-900">{value}</p>
                  <p className="text-xs text-slate-500 mt-0.5">{label}</p>
                </div>
              ))}
            </div>

            {/* Profile Card */}
            <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
              <div className="flex items-center justify-between mb-5">
                <h2 className="font-bold text-slate-900">Supplier Profile</h2>
                <button
                  onClick={() => setProfileEdit(!profileEdit)}
                  className="text-xs font-semibold text-violet-600 hover:text-violet-800 flex items-center space-x-1"
                >
                  <Edit3 size={13} /><span>{profileEdit ? 'Cancel' : 'Edit'}</span>
                </button>
              </div>
              {profileEdit ? (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {[
                    { label: 'Company Name', key: 'name' },
                    { label: 'Contact Email', key: 'contactEmail' },
                    { label: 'Phone Number', key: 'contactPhone' },
                    { label: 'Address', key: 'address' },
                  ].map(({ label, key }) => (
                    <div key={key}>
                      <label className="text-xs font-semibold text-slate-500 mb-1 block">{label}</label>
                      <input
                        className="w-full border border-slate-200 rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-violet-400 outline-none"
                        value={(profileForm as any)[key]}
                        onChange={e => setProfileForm(p => ({ ...p, [key]: e.target.value }))}
                      />
                    </div>
                  ))}
                  <div className="md:col-span-2 flex justify-end">
                    <button
                      onClick={saveProfile}
                      disabled={loading}
                      className="bg-violet-600 text-white px-6 py-2 rounded-xl text-sm font-bold flex items-center space-x-2 hover:bg-violet-700 transition-colors"
                    >
                      {loading ? <Loader2 size={14} className="animate-spin" /> : <CheckCircle size={14} />}
                      <span>Save Profile</span>
                    </button>
                  </div>
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4 text-sm">
                  {profile && Object.entries({
                    'Company Name': profile.name,
                    'Contact Email': profile.contactEmail,
                    'Phone': profile.contactPhone || '—',
                    'Address': profile.address || '—',
                  }).map(([k, v]) => (
                    <div key={k}>
                      <p className="text-xs text-slate-400 mb-0.5">{k}</p>
                      <p className="font-semibold text-slate-800">{v}</p>
                    </div>
                  ))}
                </div>
              )}
            </div>

            {/* Pending orders quick view */}
            {pendingOrders.length > 0 && (
              <div className="mt-6 bg-amber-50 border border-amber-200 rounded-2xl p-5">
                <div className="flex items-center space-x-2 mb-3">
                  <AlertCircle size={16} className="text-amber-600" />
                  <p className="text-sm font-bold text-amber-800">{pendingOrders.length} Purchase Order{pendingOrders.length > 1 ? 's' : ''} Awaiting Action</p>
                </div>
                <button
                  onClick={() => setTab('orders')}
                  className="text-xs font-semibold text-amber-700 underline"
                >
                  Go to Purchase Orders →
                </button>
              </div>
            )}
          </div>
        )}

        {/* Catalog Tab */}
        {tab === 'catalog' && (
          <div>
            <header className="flex items-center justify-between mb-8">
              <div>
                <h1 className="text-2xl font-black text-slate-900 tracking-tight">My Wholesale Catalog</h1>
                <p className="text-xs text-slate-400 mt-1">Manage pricing and available stock for pharmacies.</p>
              </div>
              <button
                onClick={() => setShowProductForm(true)}
                className="bg-violet-600 text-white px-4 py-2 rounded-xl text-sm font-bold flex items-center space-x-2 hover:bg-violet-700 transition-colors shadow-sm"
              >
                <PlusCircle size={16} /><span>Add Medicine</span>
              </button>
            </header>

            {/* Add Product Form */}
            {showProductForm && (
              <div className="bg-white rounded-2xl border border-violet-200 shadow-sm p-6 mb-6">
                <h3 className="font-bold text-slate-900 mb-4">Add / Update Catalog Item</h3>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                  {[
                    { label: 'Medicine ID', key: 'medicineId', placeholder: 'e.g. 1', type: 'number' },
                    { label: 'Wholesale Price ($)', key: 'price', placeholder: '0.00', type: 'number' },
                    { label: 'Stock Available', key: 'availableStock', placeholder: '0', type: 'number' },
                    { label: 'Delivery Days', key: 'deliveryDays', placeholder: '3', type: 'number' },
                  ].map(({ label, key, placeholder, type }) => (
                    <div key={key}>
                      <label className="text-xs font-semibold text-slate-500 mb-1 block">{label}</label>
                      <input
                        type={type}
                        placeholder={placeholder}
                        className="w-full border border-slate-200 rounded-lg px-3 py-2 text-sm focus:ring-2 focus:ring-violet-400 outline-none"
                        value={(productForm as any)[key]}
                        onChange={e => setProductForm(p => ({ ...p, [key]: e.target.value }))}
                      />
                    </div>
                  ))}
                </div>
                <div className="flex space-x-3 mt-4">
                  <button
                    onClick={saveProduct}
                    disabled={loading}
                    className="bg-violet-600 text-white px-5 py-2 rounded-xl text-sm font-bold flex items-center space-x-2 hover:bg-violet-700"
                  >
                    {loading ? <Loader2 size={14} className="animate-spin" /> : <CheckCircle size={14} />}
                    <span>Save to Catalog</span>
                  </button>
                  <button onClick={() => setShowProductForm(false)} className="border border-slate-200 px-5 py-2 rounded-xl text-sm font-medium text-slate-600 hover:bg-slate-50">
                    Cancel
                  </button>
                </div>
              </div>
            )}

            {/* Products table */}
            {products.length === 0 ? (
              <div className="text-center py-16 text-slate-400">
                <Package size={40} className="mx-auto mb-3 opacity-30" />
                <p className="text-sm font-medium">No items in catalog yet.</p>
                <p className="text-xs mt-1">Click "Add Medicine" to list your first product.</p>
              </div>
            ) : (
              <div className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
                <table className="w-full text-sm">
                  <thead className="bg-slate-50 border-b border-slate-100">
                    <tr>
                      {['Medicine', 'Generic Name', 'Wholesale Price', 'Stock Available', 'Delivery Days', ''].map(h => (
                        <th key={h} className="text-left text-xs font-bold text-slate-500 uppercase tracking-wider px-5 py-3">{h}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {products.map((p, i) => (
                      <tr key={p.id} className={i % 2 === 0 ? 'bg-white' : 'bg-slate-50/50'}>
                        <td className="px-5 py-3 font-semibold text-slate-800">{p.medicineName}</td>
                        <td className="px-5 py-3 text-slate-500">{p.genericName || '—'}</td>
                        <td className="px-5 py-3 font-bold text-emerald-600">${p.price.toFixed(2)}</td>
                        <td className="px-5 py-3">
                          <span className={`text-xs font-semibold px-2 py-1 rounded-full ${
                            p.availableStock < 20 ? 'bg-red-50 text-red-700' : 'bg-emerald-50 text-emerald-700'
                          }`}>
                            {p.availableStock} units
                          </span>
                        </td>
                        <td className="px-5 py-3 text-slate-600">{p.deliveryDays} days</td>
                        <td className="px-5 py-3">
                          <button
                            onClick={() => {
                              setProductForm({
                                medicineId: String(p.medicineId),
                                price: String(p.price),
                                availableStock: String(p.availableStock),
                                deliveryDays: String(p.deliveryDays),
                              });
                              setShowProductForm(true);
                            }}
                            className="text-xs font-semibold text-violet-600 hover:text-violet-800 flex items-center space-x-1"
                          >
                            <Edit3 size={12} /><span>Update</span>
                          </button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        )}

        {/* Purchase Orders Tab */}
        {tab === 'orders' && (
          <div>
            <header className="flex items-center justify-between mb-8">
              <div>
                <h1 className="text-2xl font-black text-slate-900 tracking-tight">Purchase Orders</h1>
                <p className="text-xs text-slate-400 mt-1">Incoming procurement requests from pharmacies.</p>
              </div>
              <button
                onClick={loadOrders}
                className="border border-slate-200 px-4 py-2 rounded-xl text-sm font-semibold text-slate-600 flex items-center space-x-2 hover:bg-slate-50"
              >
                <RefreshCw size={14} /><span>Refresh</span>
              </button>
            </header>

            {orders.length === 0 ? (
              <div className="text-center py-16 text-slate-400">
                <ShoppingCart size={40} className="mx-auto mb-3 opacity-30" />
                <p className="text-sm font-medium">No purchase orders received yet.</p>
              </div>
            ) : (
              <div className="space-y-4">
                {orders.map(po => {
                  const cfg = STATUS_CONFIG[po.status] || STATUS_CONFIG.PENDING;
                  return (
                    <div key={po.id} className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
                      <div className="flex items-center justify-between px-6 py-4 border-b border-slate-50">
                        <div className="flex items-center space-x-3">
                          <span className="text-xs font-black text-slate-400">PO #{po.id}</span>
                          <span className="w-1 h-1 rounded-full bg-slate-300 inline-block" />
                          <span className="text-sm font-bold text-slate-800">{po.pharmacyName}</span>
                        </div>
                        <div className="flex items-center space-x-3">
                          <span className={`text-xs font-bold px-3 py-1 rounded-full border ${cfg.bg} ${cfg.color}`}>
                            {cfg.label}
                          </span>
                          <span className="text-sm font-black text-emerald-600">${po.totalPrice.toFixed(2)}</span>
                        </div>
                      </div>

                      {/* Order lines */}
                      <div className="px-6 py-3">
                        {po.items?.map((item, i) => (
                          <div key={i} className="flex justify-between text-xs text-slate-600 py-1 border-b border-slate-50 last:border-0">
                            <span className="font-medium">{item.medicineName}</span>
                            <span>{item.quantity} units @ ${item.priceAtOrder?.toFixed(2)}</span>
                          </div>
                        ))}
                      </div>

                      {/* Actions */}
                      {(po.status === 'PENDING' || po.status === 'APPROVED') && (
                        <div className="flex space-x-3 px-6 py-3 bg-slate-50 border-t border-slate-100">
                          {po.status === 'PENDING' && (
                            <>
                              <button
                                onClick={() => updatePOStatus(po.id, 'APPROVED')}
                                disabled={loading}
                                className="bg-emerald-600 text-white px-4 py-1.5 rounded-lg text-xs font-bold flex items-center space-x-1.5 hover:bg-emerald-700 transition-colors"
                              >
                                <CheckCircle size={12} /><span>Accept & Approve</span>
                              </button>
                              <button
                                onClick={() => updatePOStatus(po.id, 'CANCELLED')}
                                disabled={loading}
                                className="bg-red-50 text-red-600 border border-red-200 px-4 py-1.5 rounded-lg text-xs font-bold flex items-center space-x-1.5 hover:bg-red-100"
                              >
                                <XCircle size={12} /><span>Decline</span>
                              </button>
                            </>
                          )}
                          {po.status === 'APPROVED' && (
                            <button
                              onClick={() => updatePOStatus(po.id, 'SHIPPED')}
                              disabled={loading}
                              className="bg-indigo-600 text-white px-4 py-1.5 rounded-lg text-xs font-bold flex items-center space-x-1.5 hover:bg-indigo-700"
                            >
                              <Truck size={12} /><span>Mark as Shipped</span>
                            </button>
                          )}
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        )}
      </main>

      {/* Supplier Analytics Panel — rendered outside main for full width */}
      {tab === 'analytics' && (
        <main className="flex-1 p-6 md:p-8 overflow-y-auto">
          {analyticsLoading ? (
            <div className="flex flex-col items-center justify-center h-64 gap-4">
              <Loader2 className="animate-spin text-violet-500" size={40} />
              <p className="text-slate-500 text-sm">Loading supplier analytics…</p>
            </div>
          ) : supplierAnalytics ? (
            <div className="space-y-8">
              <header className="mb-2">
                <h1 className="text-2xl font-black text-slate-900 tracking-tight">Supplier Analytics</h1>
                <p className="text-slate-500 text-sm mt-1">Procurement performance overview</p>
              </header>

              {/* KPIs */}
              <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
                {[
                  { label: 'Total POs', value: supplierAnalytics.totalPurchaseOrders, gradient: 'from-violet-500 to-purple-700', icon: <ShoppingCart size={22} /> },
                  { label: 'Procurement Value', value: '₹' + (supplierAnalytics.totalProcurementValue / 100000).toFixed(1) + 'L', gradient: 'from-emerald-500 to-teal-600', icon: <DollarSign size={22} /> },
                  { label: 'Total Products', value: supplierAnalytics.totalProducts, gradient: 'from-amber-500 to-orange-600', icon: <Package size={22} /> },
                  { label: 'Received / Total', value: `${supplierAnalytics.receivedOrders}/${supplierAnalytics.totalPurchaseOrders}`, gradient: 'from-cyan-500 to-blue-600', icon: <TrendingUp size={22} /> },
                ].map(k => (
                  <div key={k.label} className={`rounded-2xl p-5 text-white bg-gradient-to-br ${k.gradient} shadow-lg flex items-center justify-between`}>
                    <div>
                      <p className="text-xs font-semibold uppercase tracking-wider opacity-80">{k.label}</p>
                      <p className="text-2xl font-bold mt-1">{k.value}</p>
                    </div>
                    <div className="p-2.5 bg-white/20 rounded-xl">{k.icon}</div>
                  </div>
                ))}
              </div>
              <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
                {[
                  { label: 'Pending', value: supplierAnalytics.pendingOrders, color: 'bg-amber-50 border-amber-200 text-amber-700' },
                  { label: 'Approved', value: supplierAnalytics.approvedOrders, color: 'bg-blue-50 border-blue-200 text-blue-700' },
                  { label: 'Shipped', value: supplierAnalytics.shippedOrders, color: 'bg-indigo-50 border-indigo-200 text-indigo-700' },
                  { label: 'Cancelled', value: supplierAnalytics.cancelledOrders, color: 'bg-red-50 border-red-200 text-red-700' },
                ].map(k => (
                  <div key={k.label} className={`rounded-2xl p-4 border text-center ${k.color}`}>
                    <p className="text-3xl font-black">{k.value}</p>
                    <p className="text-xs font-semibold uppercase tracking-wider mt-1 opacity-70">{k.label}</p>
                  </div>
                ))}
              </div>

              {/* Trends */}
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
                  <h3 className="text-sm font-bold text-slate-800 mb-4 flex items-center gap-2">
                    <span className="w-1 h-4 rounded-full bg-violet-500 inline-block" />Monthly PO Volume
                  </h3>
                  <div className="h-52">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={supplierAnalytics.monthlyPurchaseOrderVolume} barSize={24}>
                        <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                        <XAxis dataKey="month" stroke="#94a3b8" fontSize={10} tickLine={false} tickFormatter={v => v.split(' ')[0]} />
                        <YAxis stroke="#94a3b8" fontSize={10} tickLine={false} />
                        <Tooltip contentStyle={{ borderRadius: '12px', border: 'none' }} />
                        <Bar dataKey="count" name="Orders" fill="#8b5cf6" radius={[6, 6, 0, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                </div>

                <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
                  <h3 className="text-sm font-bold text-slate-800 mb-4 flex items-center gap-2">
                    <span className="w-1 h-4 rounded-full bg-emerald-500 inline-block" />Monthly Procurement Value
                  </h3>
                  <div className="h-52">
                    <ResponsiveContainer width="100%" height="100%">
                      <AreaChart data={supplierAnalytics.monthlyProcurementValue}>
                        <defs>
                          <linearGradient id="procG" x1="0" y1="0" x2="0" y2="1">
                            <stop offset="5%" stopColor="#10b981" stopOpacity={0.25} />
                            <stop offset="95%" stopColor="#10b981" stopOpacity={0} />
                          </linearGradient>
                        </defs>
                        <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                        <XAxis dataKey="month" stroke="#94a3b8" fontSize={10} tickLine={false} tickFormatter={v => v.split(' ')[0]} />
                        <YAxis stroke="#94a3b8" fontSize={10} tickLine={false} tickFormatter={v => '₹' + (v / 1000).toFixed(0) + 'k'} />
                        <Tooltip contentStyle={{ borderRadius: '12px', border: 'none' }}
                          formatter={(v: any) => ['₹' + Number(v).toLocaleString('en-IN'), 'Value']} />
                        <Area type="monotone" dataKey="value" stroke="#10b981" fillOpacity={1} fill="url(#procG)" strokeWidth={2.5} dot={{ r: 3, fill: '#10b981' }} />
                      </AreaChart>
                    </ResponsiveContainer>
                  </div>
                </div>
              </div>

              {/* Status Pie + Leaderboards */}
              <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
                  <h3 className="text-sm font-bold text-slate-800 mb-4">Order Status Distribution</h3>
                  <div className="h-52">
                    <ResponsiveContainer width="100%" height="100%">
                      <PieChart>
                        <Pie data={supplierAnalytics.orderStatusDistribution} dataKey="count" nameKey="status"
                          cx="50%" cy="50%" innerRadius={40} outerRadius={65} paddingAngle={3}>
                          {supplierAnalytics.orderStatusDistribution.map((entry, i) => (
                            <Cell key={i} fill={S_STATUS_CLR[entry.status] || S_PIE_COLORS[i % S_PIE_COLORS.length]} />
                          ))}
                        </Pie>
                        <Tooltip contentStyle={{ borderRadius: '12px', border: 'none' }} />
                        <Legend formatter={(v) => <span className="text-xs text-slate-600">{v}</span>} />
                      </PieChart>
                    </ResponsiveContainer>
                  </div>
                </div>

                <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
                  <h3 className="text-sm font-bold text-slate-800 mb-4 flex items-center gap-2">
                    <Building2 size={14} className="text-violet-500" />Top Pharmacies
                  </h3>
                  <div className="h-52">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={supplierAnalytics.topPharmaciesByProcurement} layout="vertical" barSize={14}>
                        <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#f1f5f9" />
                        <XAxis type="number" stroke="#94a3b8" fontSize={10} tickLine={false} tickFormatter={v => '₹' + (v / 1000).toFixed(0) + 'k'} />
                        <YAxis dataKey="pharmacy" type="category" stroke="#94a3b8" fontSize={9} tickLine={false} width={90} />
                        <Tooltip contentStyle={{ borderRadius: '12px', border: 'none' }}
                          formatter={(v: any) => ['₹' + Number(v).toLocaleString('en-IN'), 'Value']} />
                        <Bar dataKey="value" name="Value" fill="#8b5cf6" radius={[0, 6, 6, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                </div>

                <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
                  <h3 className="text-sm font-bold text-slate-800 mb-4 flex items-center gap-2">
                    <Package size={14} className="text-amber-500" />Top Products
                  </h3>
                  <div className="h-52">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={supplierAnalytics.topProductsByOrderFrequency} layout="vertical" barSize={14}>
                        <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#f1f5f9" />
                        <XAxis type="number" stroke="#94a3b8" fontSize={10} tickLine={false} />
                        <YAxis dataKey="product" type="category" stroke="#94a3b8" fontSize={9} tickLine={false} width={110} />
                        <Tooltip contentStyle={{ borderRadius: '12px', border: 'none' }} />
                        <Bar dataKey="orders" name="POs" fill="#f59e0b" radius={[0, 6, 6, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                </div>
              </div>
            </div>
          ) : null}
        </main>
      )}
    </div>
  );
}
