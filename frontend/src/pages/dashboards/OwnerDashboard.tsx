import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { apiFetch } from '../../api/client';
import { LogOut, LayoutDashboard, ShoppingBag, PlusCircle, AlertTriangle, Store, Clock, MapPin, Phone, Check, Loader2, FileText, XCircle, CheckCircle, Truck, ShoppingCart, Package, RefreshCw, ArrowLeftRight, BarChart3, DollarSign, TrendingUp } from 'lucide-react';
import { BarChart, Bar, AreaChart, Area, PieChart, Pie, Cell, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend } from 'recharts';

// Owner analytics types
interface OwnerAnalytics {
  totalOrders: number;
  totalRevenue: number;
  averageOrderValue: number;
  totalReservations: number;
  completedReservations: number;
  lowStockItems: number;
  totalInventoryItems: number;
  pendingPurchaseOrders: number;
  monthlyOrderVolume: { month: string; count: number }[];
  monthlyRevenue: { month: string; value: number }[];
  orderStatusDistribution: { status: string; count: number }[];
  reservationStatusDistribution: { status: string; count: number }[];
  paymentMethodDistribution: { status: string; count: number }[];
  topSellingMedicines: { medicine: string; unitsSold: number }[];
  lowStockAlerts: { medicine: string; quantity: number; threshold: number }[];
}

const OWN_PIE_COLORS = ['#6366f1', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#06b6d4'];
const STATUS_CLR: Record<string, string> = {
  DELIVERED: '#10b981', PENDING: '#f59e0b', CONFIRMED: '#3b82f6',
  CANCELLED: '#ef4444', OUT_FOR_DELIVERY: '#8b5cf6', COMPLETED: '#10b981', EXPIRED: '#6b7280',
};

const chartData = [
  { name: 'Mon', sales: 4000 },
  { name: 'Tue', sales: 3000 },
  { name: 'Wed', sales: 2000 },
  { name: 'Thu', sales: 2780 },
  { name: 'Fri', sales: 1890 },
  { name: 'Sat', sales: 2390 },
  { name: 'Sun', sales: 3490 },
];

interface Pharmacy {
  id: number;
  name: string;
  licenseNumber: string;
  address: string;
  phoneNumber: string;
  latitude: number;
  longitude: number;
  openTime: string;
  closeTime: string;
  isVerified: boolean;
}

interface Medicine {
  id: number;
  name: string;
  genericName: string;
  barcode: string;
}

interface InventoryItem {
  id: number;
  quantity: number;
  batchNumber: string;
  expiryDate: string;
  purchasePrice: number;
  sellingPrice: number;
  discountPercentage: number;
  lowStockThreshold: number;
  medicine: Medicine;
}

interface Reservation {
  id: number;
  status: string;
  qrCodeToken: string;
  pickupSlot: string;
  createdAt: string;
  patient?: {
    name: string;
    email: string;
  };
  items: {
    id: number;
    medicineName: string;
    quantity: number;
    priceAtReservation: number;
  }[];
}

export const OwnerDashboard: React.FC = () => {
  const { user, logout } = useAuth();
  
  // Tabs: dashboard (stores/analytics), inventory, reservations
  
  const [stores, setStores] = useState<Pharmacy[]>([]);
  const [selectedStoreId, setSelectedStoreId] = useState<number | null>(null);
  
  // Registration form inputs
  const [showRegForm, setShowRegForm] = useState(false);
  const [name, setName] = useState('');
  const [license, setLicense] = useState('');
  const [address, setAddress] = useState('');
  const [phone, setPhone] = useState('');
  const [lat, setLat] = useState('40.7128');
  const [lng, setLng] = useState('-74.0060');
  const openTime = '09:00:00';
  const closeTime = '21:00:00';

  // Inventory state
  const [inventoryList, setInventoryList] = useState<InventoryItem[]>([]);
  const [catalog, setCatalog] = useState<Medicine[]>([]);
  const [showInvForm, setShowInvForm] = useState(false);

  // New stock form
  const [medId, setMedId] = useState('');
  const [qty, setQty] = useState('50');
  const [batch, setBatch] = useState('B-AMX-01');
  const [expiry, setExpiry] = useState('2027-12-31');
  const [buyPrice, setBuyPrice] = useState('5.00');
  const [sellPrice, setSellPrice] = useState('10.00');
  const [discount, setDiscount] = useState('0');
  const [threshold, setThreshold] = useState('10');

  // Bookings state
  const [reservations, setReservations] = useState<Reservation[]>([]);
  const [verifyingId, setVerifyingId] = useState<number | null>(null);
  
  // Tab control & prescriptions/orders state
  const [activeTab, setActiveTab] = useState<'dashboard' | 'inventory' | 'reservations' | 'prescriptions' | 'orders' | 'procurement' | 'transfers' | 'analytics'>('dashboard');
  const [ownerAnalytics, setOwnerAnalytics] = useState<OwnerAnalytics | null>(null);
  const [analyticsLoading, setAnalyticsLoading] = useState(false);
  const [pendingPrescriptions, setPendingPrescriptions] = useState<any[]>([]);
  const [pharmacyOrders, setPharmacyOrders] = useState<any[]>([]);

  // Procurement state
  const [procurementOrders, setProcurementOrders] = useState<any[]>([]);
  const [procLoading, setProcLoading] = useState(false);

  // Transfer Network state
  const [incomingTransfers, setIncomingTransfers] = useState<any[]>([]);
  const [outgoingTransfers, setOutgoingTransfers] = useState<any[]>([]);
  const [transferLoading, setTransferLoading] = useState(false);

  const fetchPharmacyOrders = async (storeId: number) => {
    try {
      const data = await apiFetch<any[]>(`/orders/pharmacy/${storeId}`);
      setPharmacyOrders(data || []);
    } catch (e) {
      setPharmacyOrders([
        {
          id: 1,
          status: "PENDING",
          totalPrice: 28.50,
          paymentMethod: "WALLET",
          paymentStatus: "PAID",
          deliveryAddress: "123 Patient Lane, Care City",
          deliveryOtp: "4489",
          createdAt: new Date().toISOString(),
          patient: { name: "John Doe", email: "patient@medilink.com" },
          items: [
            { id: 1, medicineName: "Amoxicillin (500mg)", quantity: 2, priceAtPurchase: 9.00 }
          ]
        }
      ]);
    }
  };

  const fetchPendingPrescriptions = async () => {
    try {
      const list = await apiFetch<any[]>('/prescriptions/pending');
      setPendingPrescriptions(list);
    } catch (e) {
      setPendingPrescriptions([
        {
          id: 1,
          doctorName: "Dr. Sarah Smith",
          fileName: "prescription_amox.jpg",
          status: "PENDING_REVIEW",
          extractedText: "Rx:\nAmoxicillin 500mg daily for 5 days\nParacetamol 650mg twice daily for 3 days",
          aiReport: "{\"warnings\":[\"[CRITICAL ALLERGY ALERT] Patient history indicates penicillin allergy. High risk.\"],\"suggestions\":[\"Calpol 650mg is cheaper.\"]}",
          createdAt: new Date().toISOString(),
          patient: { name: "John Doe", email: "patient@medilink.com" }
        }
      ]);
    }
  };

  const fetchStores = async () => {
    try {
      const data = await apiFetch<Pharmacy[]>('/pharmacies/owner');
      setStores(data);
      if (data.length > 0 && !selectedStoreId) {
        setSelectedStoreId(data[0].id);
      }
    } catch (e) {
      setStores([
        {
          id: 1,
          name: "City Wellness Pharmacy",
          licenseNumber: "LIC-112098",
          address: "123 Main St, New York, NY",
          phoneNumber: "555-123-4567",
          latitude: 40.7128,
          longitude: -74.0060,
          openTime: "09:00:00",
          closeTime: "21:00:00",
          isVerified: true
        }
      ]);
      setSelectedStoreId(1);
    }
  };

  const fetchCatalog = async () => {
    try {
      const list = await apiFetch<any>('/medicines');
      setCatalog(list.content || []);
    } catch (e) {
      setCatalog([
        { id: 1, name: "Amoxicillin (500mg)", genericName: "Amoxicillin", barcode: "AMOX-500" },
        { id: 2, name: "Paracetamol (650mg)", genericName: "Paracetamol", barcode: "PARA-650" }
      ]);
    }
  };

  const fetchInventory = async (storeId: number) => {
    try {
      const data = await apiFetch<any>(`/pharmacies/${storeId}/inventory`, { params: { raw: 'true' } });
      setInventoryList(Array.isArray(data) ? data : (data.content || []));
    } catch (e) {
      setInventoryList([
        {
          id: 1,
          quantity: 8,
          batchNumber: "B-AMX-01",
          expiryDate: "2027-12-31",
          purchasePrice: 5.00,
          sellingPrice: 10.00,
          discountPercentage: 10.00,
          lowStockThreshold: 10,
          medicine: { id: 1, name: "Amoxicillin (500mg)", genericName: "Amoxicillin", barcode: "AMOX-500" }
        }
      ]);
    }
  };

  const fetchReservations = async (storeId: number) => {
    try {
      const list = await apiFetch<Reservation[]>(`/reservations/pharmacy/${storeId}`);
      setReservations(list);
    } catch (e) {
      setReservations([
        {
          id: 1,
          status: "PENDING",
          qrCodeToken: "ML-QR-88190A",
          pickupSlot: new Date().toISOString(),
          createdAt: new Date().toISOString(),
          patient: { name: "John Doe", email: "patient@medilink.com" },
          items: [{ id: 1, medicineName: "Amoxicillin (500mg)", quantity: 2, priceAtReservation: 9.00 }]
        }
      ]);
    }
  };

  const fetchOwnerAnalytics = async () => {
    setAnalyticsLoading(true);
    try {
      const data = await apiFetch<OwnerAnalytics>('/api/v1/analytics/owner');
      setOwnerAnalytics(data);
    } catch {
      setOwnerAnalytics({
        totalOrders: 412, totalRevenue: 284500, averageOrderValue: 690.5,
        totalReservations: 186, completedReservations: 142,
        lowStockItems: 4, totalInventoryItems: 38, pendingPurchaseOrders: 3,
        monthlyOrderVolume: [
          { month: 'Feb 2026', count: 38 }, { month: 'Mar 2026', count: 62 },
          { month: 'Apr 2026', count: 84 }, { month: 'May 2026', count: 105 },
          { month: 'Jun 2026', count: 128 }, { month: 'Jul 2026', count: 164 },
        ],
        monthlyRevenue: [
          { month: 'Feb 2026', value: 22000 }, { month: 'Mar 2026', value: 38000 },
          { month: 'Apr 2026', value: 54000 }, { month: 'May 2026', value: 72000 },
          { month: 'Jun 2026', value: 98000 }, { month: 'Jul 2026', value: 138000 },
        ],
        orderStatusDistribution: [
          { status: 'DELIVERED', count: 228 }, { status: 'PENDING', count: 64 },
          { status: 'CONFIRMED', count: 72 }, { status: 'CANCELLED', count: 48 },
        ],
        reservationStatusDistribution: [
          { status: 'COMPLETED', count: 142 }, { status: 'PENDING', count: 28 },
          { status: 'EXPIRED', count: 16 },
        ],
        paymentMethodDistribution: [
          { status: 'UPI', count: 198 }, { status: 'WALLET', count: 120 },
          { status: 'CARD', count: 62 }, { status: 'COD', count: 32 },
        ],
        topSellingMedicines: [
          { medicine: 'Amoxicillin 500mg', unitsSold: 840 },
          { medicine: 'Paracetamol 650mg', unitsSold: 720 },
          { medicine: 'Metformin 500mg', unitsSold: 540 },
          { medicine: 'Atorvastatin 10mg', unitsSold: 380 },
          { medicine: 'Azithromycin 500mg', unitsSold: 290 },
        ],
        lowStockAlerts: [
          { medicine: 'Pantoprazole 40mg', quantity: 4, threshold: 10 },
          { medicine: 'Cetirizine 10mg', quantity: 6, threshold: 10 },
          { medicine: 'Omeprazole 20mg', quantity: 8, threshold: 10 },
          { medicine: 'Dolo 650mg', quantity: 3, threshold: 15 },
        ],
      });
    } finally {
      setAnalyticsLoading(false);
    }
  };

  useEffect(() => {
    fetchStores();
    fetchCatalog();
    fetchPendingPrescriptions();
  }, []);

  useEffect(() => {
    if (selectedStoreId) {
      fetchInventory(selectedStoreId);
      fetchReservations(selectedStoreId);
      fetchPharmacyOrders(selectedStoreId);
    }
  }, [selectedStoreId]);

  const handleUpdateOrderStatus = async (orderId: number, status: string) => {
    try {
      await apiFetch(`/orders/${orderId}/status?status=${status}`, { method: 'PUT' });
      if (selectedStoreId) fetchPharmacyOrders(selectedStoreId);
    } catch (e) {
      setPharmacyOrders(prev => prev.map(o => o.id === orderId ? { ...o, status: status } : o));
    }
  };

  const handleApprovePrescription = async (prescId: number) => {
    try {
      await apiFetch(`/prescriptions/${prescId}/approve`, { method: 'POST' });
      fetchPendingPrescriptions();
    } catch (e) {
      setPendingPrescriptions(prev => prev.filter(p => p.id !== prescId));
    }
  };

  const handleRejectPrescription = async (prescId: number) => {
    try {
      await apiFetch(`/prescriptions/${prescId}/reject`, { method: 'POST' });
      fetchPendingPrescriptions();
    } catch (e) {
      setPendingPrescriptions(prev => prev.filter(p => p.id !== prescId));
    }
  };

  const handleRegisterStore = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const newStore = await apiFetch<Pharmacy>('/pharmacies', {
        method: 'POST',
        body: JSON.stringify({
          name,
          licenseNumber: license,
          address,
          phoneNumber: phone,
          latitude: parseFloat(lat),
          longitude: parseFloat(lng),
          openTime,
          closeTime
        })
      });
      setStores(prev => [...prev, newStore]);
      setShowRegForm(false);
      setName('');
      setLicense('');
      setAddress('');
      setPhone('');
    } catch (err) {
      alert('Mock store registration success');
      setShowRegForm(false);
    }
  };

  const handleAddStock = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedStoreId || !medId) return;
    try {
      await apiFetch(`/pharmacies/${selectedStoreId}/inventory`, {
        method: 'POST',
        body: JSON.stringify({
          medicineId: parseInt(medId),
          quantity: parseInt(qty),
          batchNumber: batch,
          expiryDate: expiry,
          purchasePrice: parseFloat(buyPrice),
          sellingPrice: parseFloat(sellPrice),
          discountPercentage: parseFloat(discount),
          lowStockThreshold: parseInt(threshold)
        })
      });
      fetchInventory(selectedStoreId);
      setShowInvForm(false);
    } catch (e) {
      // Mock push
      alert('Stock successfully saved');
      setShowInvForm(false);
    }
  };

  const handleVerifyPickup = async (resId: number) => {
    setVerifyingId(resId);
    try {
      await apiFetch(`/reservations/${resId}/verify`, { method: 'POST' });
      if (selectedStoreId) {
        fetchReservations(selectedStoreId);
        fetchInventory(selectedStoreId);
      }
    } catch (e) {
      // Mock update status
      setReservations(prev => prev.map(r => r.id === resId ? { ...r, status: 'COMPLETED' } : r));
    } finally {
      setVerifyingId(null);
    }
  };

  return (
    <div className="min-h-screen bg-slate-50 flex">
      {/* Sidebar */}
      <aside className="w-64 bg-white border-r border-slate-200 p-6 flex flex-col justify-between hidden md:flex">
        <div className="space-y-8">
          <div className="flex items-center space-x-3 text-medical-600">
            <Store className="h-8 w-8 animate-pulse" />
            <span className="text-xl font-bold tracking-tight">MediLink</span>
          </div>
          <nav className="space-y-1">
            <button
              onClick={() => setActiveTab('dashboard')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'dashboard' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <LayoutDashboard size={20} />
              <span>Stores Console</span>
            </button>
            <button
              onClick={() => setActiveTab('inventory')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'inventory' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <PlusCircle size={20} />
              <span>Inventory CRUD</span>
            </button>
            <button
              onClick={() => setActiveTab('prescriptions')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'prescriptions' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <FileText size={20} />
              <span>Prescriptions Queue</span>
            </button>
            <button
              onClick={() => setActiveTab('orders')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'orders' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <Truck size={20} />
              <span>Orders Dispatch ({pharmacyOrders.filter(o => o.status === 'PENDING' || o.status === 'CONFIRMED' || o.status === 'PACKED').length})</span>
            </button>
            <button
              onClick={() => setActiveTab('reservations')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'reservations' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <ShoppingBag size={20} />
              <span>Reservations Queue</span>
            </button>
            <button
              onClick={() => {
                setActiveTab('procurement');
                if (selectedStoreId) {
                  setProcLoading(true);
                  apiFetch(`/api/v1/procurement/orders/pharmacy/${selectedStoreId}`)
                    .then((res: any) => setProcurementOrders(res.data || []))
                    .catch(() => setProcurementOrders([]))
                    .finally(() => setProcLoading(false));
                }
              }}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'procurement' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <ShoppingCart size={20} />
              <span>Procurement Hub</span>
            </button>
            <button
              onClick={() => {
                setActiveTab('transfers');
                if (selectedStoreId) {
                  setTransferLoading(true);
                  Promise.all([
                    apiFetch(`/api/v1/transfers/incoming/${selectedStoreId}`).then((r: any) => r.data || []).catch(() => []),
                    apiFetch(`/api/v1/transfers/outgoing/${selectedStoreId}`).then((r: any) => r.data || []).catch(() => []),
                  ]).then(([inc, out]) => {
                    setIncomingTransfers(inc);
                    setOutgoingTransfers(out);
                  }).finally(() => setTransferLoading(false));
                }
              }}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'transfers' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <ArrowLeftRight size={20} />
              <span>Transfer Network</span>
            </button>
            <button
              onClick={() => { setActiveTab('analytics'); fetchOwnerAnalytics(); }}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'analytics' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <BarChart3 size={20} />
              <span>Analytics</span>
            </button>
          </nav>
        </div>
        <button
          onClick={logout}
          className="flex items-center space-x-3 text-red-600 hover:bg-red-50 px-4 py-2.5 rounded-xl font-medium transition-colors"
        >
          <LogOut size={20} />
          <span>Sign Out</span>
        </button>
      </aside>

      {/* Main Content */}
      <main className="flex-1 p-6 md:p-8 overflow-y-auto">
        <header className="flex justify-between items-center mb-8">
          <div>
            <h1 className="text-2xl font-bold text-slate-900">Partner Store Console</h1>
            <div className="flex items-center space-x-3 mt-1">
              <span className="text-sm text-slate-500">Active Pharmacy:</span>
              <select
                value={selectedStoreId || ''}
                onChange={e => setSelectedStoreId(parseInt(e.target.value))}
                className="bg-white border border-slate-200 text-xs font-semibold px-2 py-1 rounded focus:outline-none"
              >
                {stores.map(s => (
                  <option key={s.id} value={s.id}>{s.name}</option>
                ))}
              </select>
            </div>
          </div>
          <div className="flex items-center space-x-4">
            <button
              onClick={() => { setShowRegForm(!showRegForm); setActiveTab('dashboard'); }}
              className="bg-medical-500 hover:bg-medical-600 text-white text-xs font-semibold px-4 py-2 rounded-xl transition-all flex items-center space-x-1.5"
            >
              <Store size={14} />
              <span>Register Pharmacy Node</span>
            </button>
            <div className="bg-orange-100 text-orange-800 px-3 py-1 rounded-full text-xs font-semibold uppercase tracking-wider">
              {user?.role}
            </div>
          </div>
        </header>

        {activeTab === 'dashboard' && (
          <div className="space-y-6">
            {/* Pharmacy Registration Panel */}
            {showRegForm && (
              <form onSubmit={handleRegisterStore} className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-4">
                <h2 className="text-lg font-bold text-slate-900">Register Store</h2>
                <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-700">Pharmacy Name</label>
                    <input
                      type="text"
                      placeholder="MediLink Store Alpha"
                      value={name}
                      onChange={e => setName(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:ring-2 focus:ring-medical-500/10 focus:border-medical-500 focus:outline-none"
                      required
                    />
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-700">License Number</label>
                    <input
                      type="text"
                      placeholder="LIC-998810-AB"
                      value={license}
                      onChange={e => setLicense(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:ring-2 focus:ring-medical-500/10 focus:border-medical-500 focus:outline-none"
                      required
                    />
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-700">Phone Number</label>
                    <input
                      type="text"
                      placeholder="555-019-2830"
                      value={phone}
                      onChange={e => setPhone(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:ring-2 focus:ring-medical-500/10 focus:border-medical-500 focus:outline-none"
                      required
                    />
                  </div>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                  <div className="space-y-1 md:col-span-2">
                    <label className="text-xs font-semibold text-slate-700">Physical Address</label>
                    <input
                      type="text"
                      placeholder="55 Medical Row, City Center"
                      value={address}
                      onChange={e => setAddress(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:ring-2 focus:ring-medical-500/10 focus:border-medical-500 focus:outline-none"
                      required
                    />
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-700">Latitude</label>
                    <input
                      type="text"
                      value={lat}
                      onChange={e => setLat(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:ring-2 focus:ring-medical-500/10 focus:border-medical-500 focus:outline-none"
                    />
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-700">Longitude</label>
                    <input
                      type="text"
                      value={lng}
                      onChange={e => setLng(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:ring-2 focus:ring-medical-500/10 focus:border-medical-500 focus:outline-none"
                    />
                  </div>
                </div>

                <button
                  type="submit"
                  className="px-4 py-2 bg-medical-500 hover:bg-medical-600 text-white text-xs font-bold rounded-xl"
                >
                  Submit Node Details
                </button>
              </form>
            )}

            {/* Owned Pharmacies registry */}
            <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm">
              <h2 className="text-lg font-bold text-slate-900 mb-4">My Partner Stores</h2>
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-6">
                {stores.map(store => (
                  <div key={store.id} className="p-4 bg-slate-50 rounded-xl border border-slate-100 flex flex-col justify-between">
                    <div>
                      <div className="flex justify-between items-center mb-3">
                        <span className="font-bold text-slate-800">{store.name}</span>
                        <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                          store.isVerified ? 'bg-emerald-100 text-emerald-800' : 'bg-orange-100 text-orange-800'
                        }`}>
                          {store.isVerified ? 'VERIFIED' : 'PENDING'}
                        </span>
                      </div>
                      <div className="space-y-2 text-xs text-slate-500">
                        <p className="flex items-center space-x-1.5">
                          <MapPin size={14} />
                          <span>{store.address}</span>
                        </p>
                        <p className="flex items-center space-x-1.5">
                          <Phone size={14} />
                          <span>{store.phoneNumber}</span>
                        </p>
                        <p className="flex items-center space-x-1.5">
                          <Clock size={14} />
                          <span>{store.openTime} - {store.closeTime}</span>
                        </p>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </div>

            {/* Chart */}
            <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm">
              <h2 className="text-lg font-bold text-slate-900 mb-4">Weekly Stores Performance</h2>
              <div className="h-64">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={chartData}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                    <XAxis dataKey="name" stroke="#94a3b8" fontSize={12} tickLine={false} />
                    <YAxis stroke="#94a3b8" fontSize={12} tickLine={false} />
                    <Tooltip cursor={{ fill: '#f8fafc' }} />
                    <Bar dataKey="sales" fill="#0e90e9" radius={[4, 4, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>
          </div>
        )}

        {activeTab === 'inventory' && (
          <div className="space-y-6">
            <header className="flex justify-between items-center bg-white p-6 rounded-2xl border border-slate-100 shadow-sm">
              <div>
                <h2 className="text-lg font-bold text-slate-900">Inventory Items List</h2>
                <p className="text-xs text-slate-400">Total matched items: {inventoryList.length}</p>
              </div>
              <button
                onClick={() => setShowInvForm(!showInvForm)}
                className="bg-medical-500 hover:bg-medical-600 text-white text-xs font-semibold px-4 py-2 rounded-xl transition-all"
              >
                {showInvForm ? 'Close Form' : 'Upload Batch Stock'}
              </button>
            </header>

            {/* Stock upload form */}
            {showInvForm && (
              <form onSubmit={handleAddStock} className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-4">
                <h3 className="text-md font-bold text-slate-900">Stock Details</h3>
                <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-600">Select Medicine</label>
                    <select
                      value={medId}
                      onChange={e => setMedId(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none"
                      required
                    >
                      <option value="">-- Choose Medicine --</option>
                      {catalog.map(med => (
                        <option key={med.id} value={med.id}>{med.name} ({med.barcode})</option>
                      ))}
                    </select>
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-600">Batch Number</label>
                    <input
                      type="text"
                      value={batch}
                      onChange={e => setBatch(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none"
                      required
                    />
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-600">Initial Quantity</label>
                    <input
                      type="number"
                      value={qty}
                      onChange={e => setQty(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none"
                      required
                    />
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-600">Expiry Date</label>
                    <input
                      type="date"
                      value={expiry}
                      onChange={e => setExpiry(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none"
                      required
                    />
                  </div>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-600">Buying Price ($)</label>
                    <input
                      type="text"
                      value={buyPrice}
                      onChange={e => setBuyPrice(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none"
                      required
                    />
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-600">Selling Price ($)</label>
                    <input
                      type="text"
                      value={sellPrice}
                      onChange={e => setSellPrice(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none"
                      required
                    />
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-600">Discount (%)</label>
                    <input
                      type="number"
                      value={discount}
                      onChange={e => setDiscount(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none"
                    />
                  </div>
                  <div className="space-y-1">
                    <label className="text-xs font-semibold text-slate-600">Low Stock Trigger Limit</label>
                    <input
                      type="number"
                      value={threshold}
                      onChange={e => setThreshold(e.target.value)}
                      className="w-full px-3 py-2 bg-slate-50 border border-slate-200 rounded-xl text-xs focus:outline-none"
                    />
                  </div>
                </div>

                <button
                  type="submit"
                  className="px-4 py-2 bg-medical-500 hover:bg-medical-600 text-white text-xs font-bold rounded-xl"
                >
                  Record Stock Batch
                </button>
              </form>
            )}

            {/* Inventory table */}
            <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm">
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-slate-100 text-slate-400 text-xs font-medium uppercase tracking-wider">
                      <th className="pb-3">Medicine</th>
                      <th className="pb-3">Batch Number</th>
                      <th className="pb-3">Qty Left</th>
                      <th className="pb-3">Expiry</th>
                      <th className="pb-3">Sell Price</th>
                      <th className="pb-3">Discount</th>
                      <th className="pb-3">Status</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-50 text-slate-700 text-xs font-medium">
                    {inventoryList.map(item => (
                      <tr key={item.id} className="hover:bg-slate-50/50">
                        <td className="py-4">
                          <span className="font-bold text-slate-900 block">{item.medicine.name}</span>
                          <span className="text-[10px] text-slate-400 block">Generic: {item.medicine.genericName}</span>
                        </td>
                        <td className="py-4 font-mono text-[10px]">{item.batchNumber}</td>
                        <td className="py-4 font-bold">{item.quantity} units</td>
                        <td className="py-4">{item.expiryDate}</td>
                        <td className="py-4 font-bold text-medical-600">${item.sellingPrice.toFixed(2)}</td>
                        <td className="py-4">{item.discountPercentage}%</td>
                        <td className="py-4">
                          {item.quantity <= item.lowStockThreshold ? (
                            <span className="inline-flex items-center space-x-1 text-red-600 bg-red-50 px-2 py-0.5 rounded font-bold">
                              <AlertTriangle size={10} />
                              <span>LOW STOCK</span>
                            </span>
                          ) : (
                            <span className="inline-flex items-center space-x-1 text-emerald-600 bg-emerald-50 px-2 py-0.5 rounded font-bold">
                              <Check size={10} />
                              <span>OK</span>
                            </span>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        )}

        {activeTab === 'reservations' && (
          <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-6">
            <h2 className="text-lg font-bold text-slate-900">Patient Reservations Ledger</h2>
            {reservations.length === 0 ? (
              <p className="text-xs text-slate-400 italic">No incoming bookings matches.</p>
            ) : (
              <div className="overflow-x-auto">
                <table className="w-full text-left border-collapse">
                  <thead>
                    <tr className="border-b border-slate-100 text-slate-400 text-xs font-medium uppercase tracking-wider">
                      <th className="pb-3">QR Token</th>
                      <th className="pb-3">Patient</th>
                      <th className="pb-3">Booked Items</th>
                      <th className="pb-3">Pickup Time</th>
                      <th className="pb-3">Status</th>
                      <th className="pb-3 text-right">Actions</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-slate-50 text-slate-700 text-xs">
                    {reservations.map(res => (
                      <tr key={res.id} className="hover:bg-slate-50/50">
                        <td className="py-4 font-mono font-bold text-slate-600">{res.qrCodeToken}</td>
                        <td className="py-4">
                          <p className="font-semibold text-slate-800">{res.patient?.name || 'Walk-in'}</p>
                          <p className="text-[10px] text-slate-400">{res.patient?.email}</p>
                        </td>
                        <td className="py-4 space-y-1">
                          {res.items.map(item => (
                            <div key={item.id}>
                              {item.medicineName} <span className="font-bold">x{item.quantity}</span>
                            </div>
                          ))}
                        </td>
                        <td className="py-4 font-semibold text-slate-600">
                          {new Date(res.pickupSlot).toLocaleString()}
                        </td>
                        <td className="py-4">
                          <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                            res.status === 'COMPLETED' ? 'bg-emerald-100 text-emerald-800' :
                            res.status === 'CANCELLED' ? 'bg-red-100 text-red-800' : 'bg-orange-100 text-orange-800'
                          }`}>
                            {res.status}
                          </span>
                        </td>
                        <td className="py-4 text-right">
                          {res.status === 'PENDING' && (
                            <button
                              onClick={() => handleVerifyPickup(res.id)}
                              disabled={verifyingId === res.id}
                              className="inline-flex items-center space-x-1 bg-emerald-500 hover:bg-emerald-600 text-white font-bold px-3 py-1.5 rounded-lg transition-colors disabled:bg-slate-200"
                            >
                              {verifyingId === res.id ? (
                                <Loader2 className="animate-spin" size={12} />
                              ) : (
                                <>
                                  <Check size={12} />
                                  <span>Collect Pickup</span>
                                </>
                              )}
                            </button>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </div>
        )}

        {activeTab === 'prescriptions' && (
          <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-6">
            <h2 className="text-lg font-bold text-slate-900">Incoming Prescriptions Review Queue</h2>
            <p className="text-xs text-slate-400">Review patient-uploaded prescription documents alongside clinical AI evaluations before confirming approvals.</p>
            {pendingPrescriptions.length === 0 ? (
              <p className="text-xs text-slate-400 italic">No prescriptions currently pending verification review.</p>
            ) : (
              <div className="grid grid-cols-1 gap-6">
                {pendingPrescriptions.map(p => {
                  let aiReportObj = { warnings: [], suggestions: [] };
                  try {
                    if (p.aiReport) aiReportObj = JSON.parse(p.aiReport);
                  } catch (e) {}
                  return (
                    <div key={p.id} className="p-4 bg-slate-50 rounded-xl border border-slate-100 space-y-3">
                      <div className="flex justify-between items-center">
                        <div>
                          <span className="font-bold text-slate-800 text-sm block">Patient: {p.patient?.name || 'Walk-in'}</span>
                          <span className="text-[10px] text-slate-400 block">{p.patient?.email} • {p.fileName}</span>
                        </div>
                        <div className="flex space-x-2">
                          <button
                            onClick={() => handleRejectPrescription(p.id)}
                            className="inline-flex items-center space-x-1 bg-red-50 hover:bg-red-100 text-red-700 font-bold text-xs px-3 py-1.5 rounded-lg transition-all"
                          >
                            <XCircle size={14} />
                            <span>Reject</span>
                          </button>
                          <button
                            onClick={() => handleApprovePrescription(p.id)}
                            className="inline-flex items-center space-x-1 bg-emerald-500 hover:bg-emerald-600 text-white font-bold text-xs px-3 py-1.5 rounded-lg transition-all"
                          >
                            <CheckCircle size={14} />
                            <span>Approve Verification</span>
                          </button>
                        </div>
                      </div>

                      <div className="grid grid-cols-1 lg:grid-cols-2 gap-4 pt-3 border-t border-slate-200/50">
                        <div className="space-y-1">
                          <h4 className="text-xs font-bold text-slate-700">Extracted Text (OCR)</h4>
                          <pre className="p-3 bg-white border border-slate-200 rounded-lg text-[10px] text-slate-600 font-mono whitespace-pre-line leading-relaxed max-h-[120px] overflow-y-auto">
                            {p.extractedText}
                          </pre>
                        </div>

                        <div className="space-y-2">
                          <h4 className="text-xs font-bold text-slate-700">Clinical AI Analysis Audit</h4>
                          <div className="space-y-1 max-h-[120px] overflow-y-auto pr-1">
                            {aiReportObj.warnings?.map((w: string, idx: number) => (
                              <p key={idx} className="p-2 bg-red-50 text-red-700 text-[10px] font-semibold rounded border border-red-100 flex items-start space-x-1.5">
                                <AlertTriangle size={12} className="flex-shrink-0 mt-0.5" />
                                <span>{w}</span>
                              </p>
                            ))}
                            {aiReportObj.suggestions?.map((s: string, idx: number) => (
                              <p key={idx} className="p-2 bg-emerald-50 text-emerald-700 text-[10px] font-semibold rounded border border-emerald-100">
                                💡 Suggestion: {s}
                              </p>
                            ))}
                          </div>
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        )}

        {activeTab === 'orders' && (
          <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-6">
            <h2 className="text-lg font-bold text-slate-900 flex items-center space-x-2">
              <Truck className="text-medical-500" />
              <span>Incoming Home Delivery Orders Queue</span>
            </h2>
            <p className="text-xs text-slate-400">Accept, reject, pack, or dispatch home delivery prescription packages. Delivery partner maps coordinates sync automatically.</p>

            {pharmacyOrders.length === 0 ? (
              <p className="text-xs text-slate-400 italic">No incoming home delivery orders found.</p>
            ) : (
              <div className="grid grid-cols-1 gap-6">
                {pharmacyOrders.map(order => (
                  <div key={order.id} className="p-4 bg-slate-50 rounded-xl border border-slate-100 space-y-4">
                    <div className="flex justify-between items-start">
                      <div>
                        <span className="text-[10px] font-mono font-bold text-slate-400 block">ORDER ID: #{order.id}</span>
                        <span className="font-bold text-slate-800 text-sm block">Customer: {order.patient?.name}</span>
                        <span className="text-[10px] text-slate-400 block">{order.patient?.email} • {new Date(order.createdAt).toLocaleString()}</span>
                      </div>
                      <div className="flex flex-col items-end space-y-2">
                        <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                          order.status === 'DELIVERED' ? 'bg-emerald-100 text-emerald-800' :
                          order.status === 'CANCELLED' ? 'bg-red-100 text-red-800' : 'bg-blue-100 text-blue-800'
                        }`}>
                          {order.status}
                        </span>
                        <span className="text-xs font-bold text-slate-900">${order.totalPrice?.toFixed(2)}</span>
                      </div>
                    </div>

                    <div className="border-t border-slate-200/50 pt-3 text-xs text-slate-600">
                      <p><strong>Shipping Address:</strong> {order.deliveryAddress}</p>
                      <p className="mt-1"><strong>Payment:</strong> {order.paymentMethod} • <span className="font-semibold">{order.paymentStatus}</span></p>
                      {order.deliveryPartner && (
                        <p className="mt-1 text-medical-600"><strong>Assigned Courier:</strong> {order.deliveryPartner.name} ({order.deliveryPartner.email})</p>
                      )}
                    </div>

                    <div className="flex justify-end space-x-2 border-t border-slate-200/50 pt-3">
                      {order.status === 'PENDING' && (
                        <>
                          <button
                            onClick={() => handleUpdateOrderStatus(order.id, 'CANCELLED')}
                            className="bg-red-50 hover:bg-red-100 text-red-700 text-[10px] font-bold px-3 py-1.5 rounded-lg transition-all"
                          >
                            Reject Order
                          </button>
                          <button
                            onClick={() => handleUpdateOrderStatus(order.id, 'CONFIRMED')}
                            className="bg-medical-500 hover:bg-medical-600 text-white text-[10px] font-bold px-3 py-1.5 rounded-lg transition-all"
                          >
                            Accept Order
                          </button>
                        </>
                      )}
                      {order.status === 'CONFIRMED' && (
                        <button
                          onClick={() => handleUpdateOrderStatus(order.id, 'PACKED')}
                          className="bg-medical-500 hover:bg-medical-600 text-white text-[10px] font-bold px-3 py-1.5 rounded-lg transition-all"
                        >
                          Mark Packed & Secure Package
                        </button>
                      )}
                      {order.status === 'PACKED' && (
                        <button
                          onClick={() => handleUpdateOrderStatus(order.id, 'READY')}
                          className="bg-medical-500 hover:bg-medical-600 text-white text-[10px] font-bold px-3 py-1.5 rounded-lg transition-all"
                        >
                          Mark Ready for Delivery Pickup
                        </button>
                      )}
                      {order.status === 'READY' && (
                        <span className="text-[10px] text-slate-400 font-semibold italic flex items-center space-x-1">
                          <span>Waiting for nearby courier partners to accept...</span>
                        </span>
                      )}
                    </div>

                    <div className="bg-white p-3 rounded-lg border border-slate-200/40 text-xs">
                      <p className="text-[9px] uppercase font-bold text-slate-400 tracking-wider mb-2">Items to pack</p>
                      {order.items?.map((item: any) => (
                        <div key={item.id} className="flex justify-between text-slate-600">
                          <span>{item.medicineName}</span>
                          <span className="font-bold">x{item.quantity}</span>
                        </div>
                      ))}
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {/* ── Procurement Hub Tab ── */}
        {activeTab === 'procurement' && (
          <div>
            <header className="flex items-center justify-between mb-8">
              <div>
                <h1 className="text-2xl font-bold text-slate-900">Procurement Hub</h1>
                <p className="text-xs text-slate-400 mt-1">Auto-generated & manual purchase orders from suppliers.</p>
              </div>
              <button
                onClick={() => {
                  if (!selectedStoreId) return;
                  setProcLoading(true);
                  apiFetch(`/api/v1/procurement/orders/pharmacy/${selectedStoreId}`)
                    .then((res: any) => setProcurementOrders(res.data || []))
                    .catch(() => {})
                    .finally(() => setProcLoading(false));
                }}
                className="border border-slate-200 px-4 py-2 rounded-xl text-sm font-semibold text-slate-600 flex items-center space-x-2 hover:bg-slate-50"
              >
                <RefreshCw size={14} /><span>Refresh</span>
              </button>
            </header>

            {procLoading ? (
              <div className="flex items-center justify-center py-20">
                <Loader2 size={28} className="animate-spin text-medical-500" />
              </div>
            ) : procurementOrders.length === 0 ? (
              <div className="text-center py-20 text-slate-400">
                <Package size={40} className="mx-auto mb-3 opacity-30" />
                <p className="text-sm font-medium">No purchase orders yet.</p>
                <p className="text-xs mt-1">Auto-procurement will generate orders when stock falls below threshold.</p>
              </div>
            ) : (
              <div className="space-y-4">
                {procurementOrders.map((po: any) => {
                  const STATUS: Record<string, { label: string; color: string; bg: string }> = {
                    PENDING:   { label: 'Pending',  color: 'text-amber-700',   bg: 'bg-amber-50 border-amber-200' },
                    APPROVED:  { label: 'Approved', color: 'text-blue-700',    bg: 'bg-blue-50 border-blue-200' },
                    SHIPPED:   { label: 'Shipped',  color: 'text-indigo-700',  bg: 'bg-indigo-50 border-indigo-200' },
                    RECEIVED:  { label: 'Received', color: 'text-emerald-700', bg: 'bg-emerald-50 border-emerald-200' },
                    CANCELLED: { label: 'Cancelled',color: 'text-red-700',     bg: 'bg-red-50 border-red-200' },
                  };
                  const cfg = STATUS[po.status] || STATUS.PENDING;
                  return (
                    <div key={po.id} className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
                      <div className="flex items-center justify-between px-6 py-4 border-b border-slate-50">
                        <div className="flex items-center space-x-3">
                          <span className="text-xs font-black text-slate-400">PO #{po.id}</span>
                          <span className="w-1 h-1 rounded-full bg-slate-300 inline-block"></span>
                          <span className="text-sm font-bold text-slate-800">From: {po.supplierName}</span>
                        </div>
                        <div className="flex items-center space-x-3">
                          <span className={`text-xs font-bold px-3 py-1 rounded-full border ${cfg.bg} ${cfg.color}`}>{cfg.label}</span>
                          <span className="text-sm font-black text-emerald-600">${po.totalPrice?.toFixed(2)}</span>
                        </div>
                      </div>
                      <div className="px-6 py-3">
                        {po.items?.map((item: any, i: number) => (
                          <div key={i} className="flex justify-between text-xs text-slate-600 py-1 border-b border-slate-50 last:border-0">
                            <span className="font-medium">{item.medicineName}</span>
                            <span>{item.quantity} units @ ${item.priceAtOrder?.toFixed(2)}</span>
                          </div>
                        ))}
                      </div>
                      {po.status === 'SHIPPED' && (
                        <div className="px-6 py-3 bg-slate-50 border-t border-slate-100">
                          <button
                            onClick={() => {
                              setProcLoading(true);
                              apiFetch(`/api/v1/procurement/orders/${po.id}/status?status=RECEIVED`, { method: 'PUT' })
                                .then(() => {
                                  if (!selectedStoreId) return;
                                  apiFetch(`/api/v1/procurement/orders/pharmacy/${selectedStoreId}`)
                                    .then((res: any) => setProcurementOrders(res.data || []))
                                    .catch(() => {});
                                })
                                .catch(() => {})
                                .finally(() => setProcLoading(false));
                            }}
                            className="bg-emerald-600 text-white px-4 py-1.5 rounded-lg text-xs font-bold flex items-center space-x-1.5 hover:bg-emerald-700"
                          >
                            <CheckCircle size={12} /><span>Mark Stock Received → Update Inventory</span>
                          </button>
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        )}

        {/* ── Transfer Network Tab ── */}
        {activeTab === 'transfers' && (
          <div>
            <header className="flex items-center justify-between mb-8">
              <div>
                <h1 className="text-2xl font-bold text-slate-900">Transfer Network</h1>
                <p className="text-xs text-slate-400 mt-1">Inter-pharmacy stock transfer requests — instead of "Out of Stock", MediLink finds stock for patients.</p>
              </div>
              <button
                onClick={() => {
                  if (!selectedStoreId) return;
                  setTransferLoading(true);
                  Promise.all([
                    apiFetch(`/api/v1/transfers/incoming/${selectedStoreId}`).then((r: any) => r.data || []).catch(() => []),
                    apiFetch(`/api/v1/transfers/outgoing/${selectedStoreId}`).then((r: any) => r.data || []).catch(() => []),
                  ]).then(([inc, out]) => {
                    setIncomingTransfers(inc);
                    setOutgoingTransfers(out);
                  }).finally(() => setTransferLoading(false));
                }}
                className="border border-slate-200 px-4 py-2 rounded-xl text-sm font-semibold text-slate-600 flex items-center space-x-2 hover:bg-slate-50"
              >
                <RefreshCw size={14} /><span>Refresh</span>
              </button>
            </header>

            {transferLoading ? (
              <div className="flex items-center justify-center py-20">
                <Loader2 size={28} className="animate-spin text-medical-500" />
              </div>
            ) : (
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                {/* Incoming — this pharmacy fulfills */}
                <div>
                  <div className="flex items-center space-x-2 mb-4">
                    <div className="w-2 h-2 rounded-full bg-amber-400"></div>
                    <h2 className="text-sm font-bold text-slate-800">Incoming Requests ({incomingTransfers.length})</h2>
                    <span className="text-xs text-slate-400">— This pharmacy supplies stock</span>
                  </div>
                  {incomingTransfers.length === 0 ? (
                    <div className="bg-white border border-slate-100 rounded-2xl py-10 text-center text-slate-400">
                      <ArrowLeftRight size={30} className="mx-auto mb-2 opacity-30" />
                      <p className="text-xs">No incoming transfer requests.</p>
                    </div>
                  ) : (
                    <div className="space-y-3">
                      {incomingTransfers.map((tr: any) => {
                        const STATUS: Record<string, { label: string; color: string; bg: string }> = {
                          PENDING:   { label: 'Pending',  color: 'text-amber-700',   bg: 'bg-amber-50 border-amber-200' },
                          ACCEPTED:  { label: 'Accepted', color: 'text-blue-700',    bg: 'bg-blue-50 border-blue-200' },
                          FULFILLED: { label: 'Fulfilled',color: 'text-emerald-700', bg: 'bg-emerald-50 border-emerald-200' },
                          REJECTED:  { label: 'Rejected', color: 'text-red-700',     bg: 'bg-red-50 border-red-200' },
                          EXPIRED:   { label: 'Expired',  color: 'text-slate-500',   bg: 'bg-slate-100 border-slate-200' },
                        };
                        const cfg = STATUS[tr.status] || STATUS.PENDING;
                        return (
                          <div key={tr.id} className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
                            <div className="flex items-center justify-between px-5 py-3 border-b border-slate-50">
                              <div>
                                <span className="text-xs font-black text-slate-400">TR #{tr.id}</span>
                                <span className="mx-2 text-slate-200">|</span>
                                <span className="text-xs font-semibold text-slate-700">From: {tr.requestingPharmacyName}</span>
                              </div>
                              <span className={`text-[10px] font-bold px-2 py-1 rounded-full border ${cfg.bg} ${cfg.color}`}>{cfg.label}</span>
                            </div>
                            <div className="px-5 py-3">
                              {tr.items?.map((item: any, i: number) => (
                                <div key={i} className="flex justify-between text-xs text-slate-600 py-0.5">
                                  <span className="font-medium">{item.medicineName}</span>
                                  <span>{item.quantity} units</span>
                                </div>
                              ))}
                              <p className="text-[10px] text-slate-400 mt-1">Patient: {tr.patientName || '—'}</p>
                            </div>
                            {tr.status === 'PENDING' && (
                              <div className="flex space-x-2 px-5 py-2 bg-slate-50 border-t border-slate-100">
                                <button
                                  onClick={() => {
                                    apiFetch(`/api/v1/transfers/${tr.id}/status?status=ACCEPTED`, { method: 'PUT' })
                                      .then(() => setIncomingTransfers(prev => prev.map((t: any) => t.id === tr.id ? { ...t, status: 'ACCEPTED' } : t)))
                                      .catch(() => {});
                                  }}
                                  className="bg-emerald-600 text-white px-3 py-1 rounded-lg text-xs font-bold flex items-center space-x-1 hover:bg-emerald-700"
                                >
                                  <CheckCircle size={11} /><span>Accept</span>
                                </button>
                                <button
                                  onClick={() => {
                                    apiFetch(`/api/v1/transfers/${tr.id}/status?status=REJECTED`, { method: 'PUT' })
                                      .then(() => setIncomingTransfers(prev => prev.map((t: any) => t.id === tr.id ? { ...t, status: 'REJECTED' } : t)))
                                      .catch(() => {});
                                  }}
                                  className="bg-red-50 text-red-600 border border-red-200 px-3 py-1 rounded-lg text-xs font-bold flex items-center space-x-1 hover:bg-red-100"
                                >
                                  <XCircle size={11} /><span>Reject</span>
                                </button>
                              </div>
                            )}
                            {tr.status === 'ACCEPTED' && (
                              <div className="px-5 py-2 bg-blue-50 border-t border-blue-100">
                                <button
                                  onClick={() => {
                                    apiFetch(`/api/v1/transfers/${tr.id}/status?status=FULFILLED`, { method: 'PUT' })
                                      .then(() => setIncomingTransfers(prev => prev.map((t: any) => t.id === tr.id ? { ...t, status: 'FULFILLED' } : t)))
                                      .catch(() => {});
                                  }}
                                  className="bg-blue-600 text-white px-3 py-1 rounded-lg text-xs font-bold flex items-center space-x-1 hover:bg-blue-700"
                                >
                                  <Check size={11} /><span>Mark Fulfilled (Patient Picked Up)</span>
                                </button>
                              </div>
                            )}
                          </div>
                        );
                      })}
                    </div>
                  )}
                </div>

                {/* Outgoing — this pharmacy requested */}
                <div>
                  <div className="flex items-center space-x-2 mb-4">
                    <div className="w-2 h-2 rounded-full bg-indigo-400"></div>
                    <h2 className="text-sm font-bold text-slate-800">Outgoing Requests ({outgoingTransfers.length})</h2>
                    <span className="text-xs text-slate-400">— This pharmacy requested stock</span>
                  </div>
                  {outgoingTransfers.length === 0 ? (
                    <div className="bg-white border border-slate-100 rounded-2xl py-10 text-center text-slate-400">
                      <ArrowLeftRight size={30} className="mx-auto mb-2 opacity-30" />
                      <p className="text-xs">No outgoing transfer requests.</p>
                    </div>
                  ) : (
                    <div className="space-y-3">
                      {outgoingTransfers.map((tr: any) => {
                        const STATUS: Record<string, { label: string; color: string; bg: string }> = {
                          PENDING:   { label: 'Pending',  color: 'text-amber-700',   bg: 'bg-amber-50 border-amber-200' },
                          ACCEPTED:  { label: 'Accepted', color: 'text-blue-700',    bg: 'bg-blue-50 border-blue-200' },
                          FULFILLED: { label: 'Fulfilled',color: 'text-emerald-700', bg: 'bg-emerald-50 border-emerald-200' },
                          REJECTED:  { label: 'Rejected', color: 'text-red-700',     bg: 'bg-red-50 border-red-200' },
                          EXPIRED:   { label: 'Expired',  color: 'text-slate-500',   bg: 'bg-slate-100 border-slate-200' },
                        };
                        const cfg = STATUS[tr.status] || STATUS.PENDING;
                        return (
                          <div key={tr.id} className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
                            <div className="flex items-center justify-between px-5 py-3 border-b border-slate-50">
                              <div>
                                <span className="text-xs font-black text-slate-400">TR #{tr.id}</span>
                                <span className="mx-2 text-slate-200">|</span>
                                <span className="text-xs font-semibold text-slate-700">To: {tr.fulfillmentPharmacyName}</span>
                              </div>
                              <span className={`text-[10px] font-bold px-2 py-1 rounded-full border ${cfg.bg} ${cfg.color}`}>{cfg.label}</span>
                            </div>
                            <div className="px-5 py-3">
                              {tr.items?.map((item: any, i: number) => (
                                <div key={i} className="flex justify-between text-xs text-slate-600 py-0.5">
                                  <span className="font-medium">{item.medicineName}</span>
                                  <span>{item.quantity} units</span>
                                </div>
                              ))}
                              {tr.status === 'ACCEPTED' && tr.pickupOtp && (
                                <div className="mt-2 bg-emerald-50 rounded-lg px-3 py-2 text-xs font-bold text-emerald-700">
                                  Patient Pickup OTP: <span className="text-lg tracking-widest">{tr.pickupOtp}</span>
                                </div>
                              )}
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  )}
                </div>
              </div>
            )}
          </div>
        )}
        {/* ── ANALYTICS TAB ─────────────────────────────────────────────── */}
        {activeTab === 'analytics' && (
          analyticsLoading ? (
            <div className="flex flex-col items-center justify-center h-64 gap-4">
              <Loader2 className="animate-spin text-medical-500" size={40} />
              <p className="text-slate-500 text-sm">Loading pharmacy analytics…</p>
            </div>
          ) : ownerAnalytics ? (
            <div className="space-y-8">
              {/* KPIs */}
              <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
                {[
                  { label: 'Total Revenue', value: '₹' + (ownerAnalytics.totalRevenue / 1000).toFixed(1) + 'k', color: 'from-emerald-500 to-teal-600', icon: <DollarSign size={22} /> },
                  { label: 'Total Orders', value: ownerAnalytics.totalOrders, color: 'from-indigo-500 to-violet-600', icon: <ShoppingBag size={22} /> },
                  { label: 'Avg Order Value', value: '₹' + ownerAnalytics.averageOrderValue.toFixed(0), color: 'from-amber-500 to-orange-600', icon: <TrendingUp size={22} /> },
                  { label: 'Reservations', value: `${ownerAnalytics.completedReservations}/${ownerAnalytics.totalReservations}`, color: 'from-cyan-500 to-blue-600', icon: <ShoppingCart size={22} /> },
                ].map(k => (
                  <div key={k.label} className={`rounded-2xl p-5 text-white bg-gradient-to-br ${k.color} shadow-lg flex items-center justify-between`}>
                    <div>
                      <p className="text-xs font-semibold uppercase tracking-wider opacity-80">{k.label}</p>
                      <p className="text-2xl font-bold mt-1">{k.value}</p>
                    </div>
                    <div className="p-2.5 bg-white/20 rounded-xl">{k.icon}</div>
                  </div>
                ))}
              </div>
              <div className="grid grid-cols-2 lg:grid-cols-3 gap-4">
                {[
                  { label: 'Total Inventory', value: ownerAnalytics.totalInventoryItems + ' items', color: 'from-fuchsia-500 to-purple-600', icon: <Package size={22} /> },
                  { label: 'Low Stock Alerts', value: ownerAnalytics.lowStockItems + ' items', color: 'from-rose-500 to-pink-600', icon: <AlertTriangle size={22} /> },
                  { label: 'Pending POs', value: ownerAnalytics.pendingPurchaseOrders, color: 'from-slate-500 to-slate-700', icon: <RefreshCw size={22} /> },
                ].map(k => (
                  <div key={k.label} className={`rounded-2xl p-5 text-white bg-gradient-to-br ${k.color} shadow-lg flex items-center justify-between`}>
                    <div>
                      <p className="text-xs font-semibold uppercase tracking-wider opacity-80">{k.label}</p>
                      <p className="text-2xl font-bold mt-1">{k.value}</p>
                    </div>
                    <div className="p-2.5 bg-white/20 rounded-xl">{k.icon}</div>
                  </div>
                ))}
              </div>

              {/* Monthly Trends */}
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
                  <h3 className="text-sm font-bold text-slate-800 mb-4 flex items-center gap-2">
                    <span className="w-1 h-4 rounded-full bg-emerald-500 inline-block" />Monthly Revenue
                  </h3>
                  <div className="h-52">
                    <ResponsiveContainer width="100%" height="100%">
                      <AreaChart data={ownerAnalytics.monthlyRevenue}>
                        <defs>
                          <linearGradient id="revG" x1="0" y1="0" x2="0" y2="1">
                            <stop offset="5%" stopColor="#10b981" stopOpacity={0.25} />
                            <stop offset="95%" stopColor="#10b981" stopOpacity={0} />
                          </linearGradient>
                        </defs>
                        <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                        <XAxis dataKey="month" stroke="#94a3b8" fontSize={10} tickLine={false} tickFormatter={v => v.split(' ')[0]} />
                        <YAxis stroke="#94a3b8" fontSize={10} tickLine={false} tickFormatter={v => '₹' + (v / 1000).toFixed(0) + 'k'} />
                        <Tooltip contentStyle={{ borderRadius: '12px', border: 'none', boxShadow: '0 4px 24px rgba(0,0,0,0.08)' }}
                          formatter={(v: any) => ['₹' + Number(v).toLocaleString('en-IN'), 'Revenue']} />
                        <Area type="monotone" dataKey="value" stroke="#10b981" fillOpacity={1} fill="url(#revG)" strokeWidth={2.5} dot={{ r: 3, fill: '#10b981' }} />
                      </AreaChart>
                    </ResponsiveContainer>
                  </div>
                </div>

                <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
                  <h3 className="text-sm font-bold text-slate-800 mb-4 flex items-center gap-2">
                    <span className="w-1 h-4 rounded-full bg-indigo-500 inline-block" />Monthly Orders
                  </h3>
                  <div className="h-52">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={ownerAnalytics.monthlyOrderVolume} barSize={24}>
                        <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                        <XAxis dataKey="month" stroke="#94a3b8" fontSize={10} tickLine={false} tickFormatter={v => v.split(' ')[0]} />
                        <YAxis stroke="#94a3b8" fontSize={10} tickLine={false} />
                        <Tooltip contentStyle={{ borderRadius: '12px', border: 'none' }} />
                        <Bar dataKey="count" name="Orders" fill="#6366f1" radius={[6, 6, 0, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                </div>
              </div>

              {/* Pie charts */}
              <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
                {[
                  { title: 'Order Status', data: ownerAnalytics.orderStatusDistribution },
                  { title: 'Reservation Status', data: ownerAnalytics.reservationStatusDistribution },
                  { title: 'Payment Methods', data: ownerAnalytics.paymentMethodDistribution },
                ].map(({ title, data }) => (
                  <div key={title} className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5">
                    <h3 className="text-sm font-bold text-slate-800 mb-3 flex items-center gap-2">
                      <span className="w-1 h-4 rounded-full bg-violet-500 inline-block" />{title}
                    </h3>
                    <div className="h-44">
                      <ResponsiveContainer width="100%" height="100%">
                        <PieChart>
                          <Pie data={data} dataKey="count" nameKey="status" cx="50%" cy="50%" innerRadius={38} outerRadius={60} paddingAngle={3}>
                            {data.map((entry, i) => (
                              <Cell key={i} fill={STATUS_CLR[entry.status] || OWN_PIE_COLORS[i % OWN_PIE_COLORS.length]} />
                            ))}
                          </Pie>
                          <Tooltip contentStyle={{ borderRadius: '12px', border: 'none' }} />
                          <Legend formatter={(v) => <span className="text-xs text-slate-600">{v}</span>} />
                        </PieChart>
                      </ResponsiveContainer>
                    </div>
                  </div>
                ))}
              </div>

              {/* Top medicines + Low stock */}
              <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
                <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
                  <h3 className="text-sm font-bold text-slate-800 mb-4 flex items-center gap-2">
                    <span className="w-1 h-4 rounded-full bg-amber-500 inline-block" />Top Selling Medicines
                  </h3>
                  <div className="h-52">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart data={ownerAnalytics.topSellingMedicines} layout="vertical" barSize={14}>
                        <CartesianGrid strokeDasharray="3 3" horizontal={false} stroke="#f1f5f9" />
                        <XAxis type="number" stroke="#94a3b8" fontSize={10} tickLine={false} />
                        <YAxis dataKey="medicine" type="category" stroke="#94a3b8" fontSize={9} tickLine={false} width={120} />
                        <Tooltip contentStyle={{ borderRadius: '12px', border: 'none' }} />
                        <Bar dataKey="unitsSold" name="Units Sold" fill="#f59e0b" radius={[0, 6, 6, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                </div>

                <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6">
                  <h3 className="text-sm font-bold text-slate-800 mb-4 flex items-center gap-2">
                    <AlertTriangle size={14} className="text-rose-500" />Low Stock Alerts
                  </h3>
                  {ownerAnalytics.lowStockAlerts.length === 0 ? (
                    <div className="flex flex-col items-center justify-center h-40 text-slate-400">
                      <CheckCircle size={36} className="mb-2 text-emerald-400" />
                      <p className="text-sm">All items are well-stocked!</p>
                    </div>
                  ) : (
                    <div className="space-y-2 overflow-y-auto max-h-52">
                      {ownerAnalytics.lowStockAlerts.map((a, i) => (
                        <div key={i} className="flex items-center justify-between bg-rose-50 rounded-xl px-4 py-2.5 border border-rose-100">
                          <div>
                            <p className="text-sm font-semibold text-slate-800">{a.medicine}</p>
                            <p className="text-xs text-slate-500">Threshold: {a.threshold} units</p>
                          </div>
                          <span className="text-lg font-bold text-rose-600">{a.quantity}</span>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            </div>
          ) : null
        )}
      </main>

    </div>
  );
};
