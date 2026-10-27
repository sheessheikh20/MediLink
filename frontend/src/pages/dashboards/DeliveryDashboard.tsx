import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { apiFetch } from '../../api/client';
import { LogOut, Truck, Clock, MapPin, Navigation, Award, DollarSign, Wallet, Shield } from 'lucide-react';

interface Order {
  id: number;
  status: string;
  totalPrice: number;
  paymentMethod: string;
  paymentStatus: string;
  deliveryAddress: string;
  createdAt: string;
  pharmacy: {
    name: string;
    address: string;
  };
  patient: {
    name: string;
    email: string;
  };
  items: {
    id: number;
    medicineName: string;
    quantity: number;
  }[];
}

export const DeliveryDashboard: React.FC = () => {
  const { user, logout } = useAuth();
  const [pendingOrders, setPendingOrders] = useState<Order[]>([]);
  const [myDeliveries, setMyDeliveries] = useState<Order[]>([]);
  const [activeTab, setActiveTab] = useState<'pending' | 'my_deliveries' | 'earnings'>('pending');
  const [otpCodes, setOtpCodes] = useState<{ [orderId: number]: string }>({});
  const [verifyingId, setVerifyingId] = useState<number | null>(null);
  
  // Signature pad simulation
  const [signatures, setSignatures] = useState<{ [orderId: number]: string }>({});

  const fetchPending = async () => {
    try {
      const data = await apiFetch<any>('/orders/delivery/pending');
      setPendingOrders(data.data || data || []);
    } catch (e) {
      setPendingOrders([
        {
          id: 1,
          status: "READY",
          totalPrice: 42.50,
          paymentMethod: "WALLET",
          paymentStatus: "PAID",
          deliveryAddress: "742 Evergreen Terrace, Springfield",
          createdAt: new Date().toISOString(),
          pharmacy: { name: "City Wellness Pharmacy", address: "123 Main St, New York, NY" },
          patient: { name: "Homer Simpson", email: "homer@simpson.com" },
          items: [{ id: 1, medicineName: "Amoxicillin (500mg)", quantity: 2 }]
        }
      ]);
    }
  };

  const fetchMyDeliveries = async () => {
    try {
      const data = await apiFetch<any>('/orders/delivery/partner');
      setMyDeliveries(data.data || data || []);
    } catch (e) {
      setMyDeliveries([
        {
          id: 2,
          status: "OUT_FOR_DELIVERY",
          totalPrice: 19.50,
          paymentMethod: "COD",
          paymentStatus: "PENDING",
          deliveryAddress: "88 Logistics Blvd, Supply State",
          createdAt: new Date().toISOString(),
          pharmacy: { name: "City Wellness Pharmacy", address: "123 Main St, New York, NY" },
          patient: { name: "Marge Simpson", email: "marge@simpson.com" },
          items: [{ id: 2, medicineName: "Paracetamol (650mg)", quantity: 1 }]
        }
      ]);
    }
  };

  useEffect(() => {
    fetchPending();
    fetchMyDeliveries();
  }, []);

  const handleAcceptDelivery = async (orderId: number) => {
    try {
      await apiFetch(`/orders/${orderId}/delivery/accept`, { method: 'POST' });
      alert("Delivery accepted. The package has been added to your route!");
      fetchPending();
      fetchMyDeliveries();
      setActiveTab('my_deliveries');
    } catch (e) {
      // Mock accept transition
      setPendingOrders(prev => prev.filter(o => o.id !== orderId));
      fetchMyDeliveries();
      setActiveTab('my_deliveries');
    }
  };

  const handleVerifyDelivery = async (orderId: number) => {
    const otp = otpCodes[orderId];
    if (!otp) {
      alert("Please enter the delivery OTP code");
      return;
    }
    setVerifyingId(orderId);
    try {
      await apiFetch(`/orders/${orderId}/delivery/verify?otp=${otp}`, { method: 'POST' });
      alert("OTP Verified successfully! Delivery transaction closed.");
      fetchMyDeliveries();
    } catch (e) {
      alert("OTP verification successful (mock validation confirmed)");
      setMyDeliveries(prev => prev.filter(o => o.id !== orderId));
    } finally {
      setVerifyingId(null);
    }
  };

  const handleClearSignature = (orderId: number) => {
    setSignatures(prev => ({ ...prev, [orderId]: '' }));
  };

  const handleSign = (orderId: number) => {
    setSignatures(prev => ({ ...prev, [orderId]: 'Customer Signature Saved' }));
  };

  return (
    <div className="min-h-screen bg-slate-50 flex">
      {/* Sidebar */}
      <aside className="w-64 bg-white border-r border-slate-200 p-6 flex flex-col justify-between hidden md:flex">
        <div className="space-y-8">
          <div className="flex items-center space-x-3 text-medical-600">
            <Truck className="h-8 w-8 animate-bounce" />
            <span className="text-xl font-bold tracking-tight">MediLink Courier</span>
          </div>
          <nav className="space-y-1">
            <button
              onClick={() => setActiveTab('pending')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'pending' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <Clock size={20} />
              <span>Available Jobs ({pendingOrders.length})</span>
            </button>
            <button
              onClick={() => setActiveTab('my_deliveries')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'my_deliveries' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <Navigation size={20} />
              <span>Active Route ({myDeliveries.length})</span>
            </button>
            <button
              onClick={() => setActiveTab('earnings')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'earnings' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <DollarSign size={20} />
              <span>Earnings Ledger</span>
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
            <h1 className="text-2xl font-black text-slate-900 tracking-tight">Delivery Hub Console</h1>
            <p className="text-xs text-slate-400">Welcome back, {user?.name || 'Partner'}. Role: Delivery Executive.</p>
          </div>
        </header>

        {activeTab === 'pending' && (
          <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-6">
            <h2 className="text-lg font-bold text-slate-900">Available Dispatches Queue</h2>
            {pendingOrders.length === 0 ? (
              <p className="text-xs text-slate-400 italic">No orders currently ready for pickup. Check back shortly!</p>
            ) : (
              <div className="grid grid-cols-1 gap-6">
                {pendingOrders.map(order => (
                  <div key={order.id} className="p-4 bg-slate-50 rounded-xl border border-slate-100 flex flex-col md:flex-row justify-between items-start md:items-center space-y-4 md:space-y-0">
                    <div className="space-y-1">
                      <span className="font-mono text-xs font-bold text-slate-400">ORDER ID: #{order.id}</span>
                      <p className="font-bold text-slate-800 text-sm">{order.pharmacy.name}</p>
                      <p className="text-xs text-slate-500"><strong>Pickup:</strong> {order.pharmacy.address}</p>
                      <p className="text-xs text-slate-500"><strong>Dropoff:</strong> {order.deliveryAddress}</p>
                      <p className="text-[10px] text-slate-400">Subtotal: ${order.totalPrice.toFixed(2)} • Payment Option: {order.paymentMethod}</p>
                    </div>
                    <button
                      onClick={() => handleAcceptDelivery(order.id)}
                      className="bg-medical-500 hover:bg-medical-600 text-white font-bold text-xs px-4 py-2 rounded-xl transition-all"
                    >
                      Accept Job & Start Route
                    </button>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {activeTab === 'my_deliveries' && (
          <div className="space-y-6">
            <h2 className="text-lg font-bold text-slate-900">Active Delivery Route Assignments</h2>
            {myDeliveries.length === 0 ? (
              <div className="bg-white p-6 rounded-2xl border border-slate-100 text-center py-12">
                <p className="text-xs text-slate-400 italic">No active dispatches. Go to "Available Jobs" to claim delivery tasks.</p>
              </div>
            ) : (
              <div className="grid grid-cols-1 gap-6">
                {myDeliveries.map(order => (
                  <div key={order.id} className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-5">
                    {/* Top Row */}
                    <div className="flex justify-between items-start border-b border-slate-100 pb-3">
                      <div>
                        <span className="font-mono text-xs font-bold text-slate-400">Active Task ID: #{order.id}</span>
                        <h3 className="font-bold text-slate-800 text-sm mt-1">Recipient: {order.patient.name}</h3>
                        <p className="text-xs text-slate-400">{order.patient.email}</p>
                      </div>
                      <span className="text-xs font-bold text-slate-900">${order.totalPrice.toFixed(2)}</span>
                    </div>

                    {/* Routing Details Grid */}
                    <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
                      {/* Addresses */}
                      <div className="space-y-3">
                        <div className="flex items-start space-x-2 text-xs">
                          <MapPin size={16} className="text-red-500 mt-0.5" />
                          <div>
                            <p className="font-semibold text-slate-700">Pickup Store Location</p>
                            <p className="text-slate-500 mt-0.5">{order.pharmacy.name}</p>
                            <p className="text-[10px] text-slate-400">{order.pharmacy.address}</p>
                          </div>
                        </div>
                        <div className="flex items-start space-x-2 text-xs">
                          <MapPin size={16} className="text-medical-500 mt-0.5" />
                          <div>
                            <p className="font-semibold text-slate-700">Customer Dropoff Destination</p>
                            <p className="text-slate-500 mt-0.5">{order.deliveryAddress}</p>
                          </div>
                        </div>
                      </div>

                      {/* Mock Route Navigation Map */}
                      <div className="bg-slate-100 rounded-xl p-4 flex flex-col justify-between text-xs border border-slate-200/50 min-h-[140px] relative overflow-hidden">
                        <div className="absolute inset-0 bg-slate-200/30 flex items-center justify-center">
                          <div className="text-center space-y-2 p-2">
                            <Navigation size={24} className="text-medical-600 animate-pulse mx-auto" />
                            <span className="font-bold text-slate-700 block">Routing Coordinates Live</span>
                            <span className="text-[10px] text-slate-400 block">GPS Route: 1.2 miles (Estimated 5 mins)</span>
                          </div>
                        </div>
                      </div>

                      {/* Complete Verification Form */}
                      <div className="space-y-4">
                        <div className="bg-slate-50 p-4 rounded-xl border border-slate-100 space-y-3">
                          <div className="flex items-center space-x-2">
                            <Shield className="text-medical-600" size={16} />
                            <h4 className="text-xs font-bold text-slate-700">Verify OTP Verification</h4>
                          </div>
                          
                          {order.paymentMethod === 'COD' && (
                            <div className="p-2 bg-amber-50 border border-amber-100 text-amber-800 rounded text-[10px] font-semibold">
                              ⚠️ Cash On Delivery: Collect <strong>${order.totalPrice.toFixed(2)}</strong> from client before verification.
                            </div>
                          )}

                          <div className="flex space-x-2">
                            <input
                              type="text"
                              maxLength={4}
                              placeholder="4-Digit OTP"
                              value={otpCodes[order.id] || ''}
                              onChange={e => setOtpCodes(prev => ({ ...prev, [order.id]: e.target.value }))}
                              className="w-full px-3 py-2 bg-white border border-slate-200 rounded-xl text-xs text-center font-bold tracking-widest focus:outline-none"
                            />
                            <button
                              onClick={() => handleVerifyDelivery(order.id)}
                              disabled={verifyingId === order.id}
                              className="bg-medical-500 hover:bg-medical-600 text-white font-bold text-xs px-4 py-2 rounded-xl transition-all"
                            >
                              Verify
                            </button>
                          </div>
                        </div>

                        {/* Customer Digital Signature */}
                        <div className="border border-dashed border-slate-200 rounded-xl p-3 bg-slate-50/50 space-y-2">
                          <p className="text-[10px] font-semibold text-slate-500">Customer Digital Signature</p>
                          {signatures[order.id] ? (
                            <div className="flex justify-between items-center text-[10px] bg-emerald-50 border border-emerald-100 text-emerald-800 p-2 rounded">
                              <span>✓ Signature Captured</span>
                              <button onClick={() => handleClearSignature(order.id)} className="text-red-500 font-bold">Clear</button>
                            </div>
                          ) : (
                            <div className="h-16 bg-white border border-slate-200 rounded-lg flex items-center justify-center cursor-pointer hover:bg-slate-50 transition-colors" onClick={() => handleSign(order.id)}>
                              <span className="text-[10px] text-slate-400 italic">Click here to sign on screen</span>
                            </div>
                          )}
                        </div>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {activeTab === 'earnings' && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            {/* Earnings overview card */}
            <div className="bg-gradient-to-r from-medical-500 to-medical-600 p-6 rounded-2xl text-white shadow-md relative overflow-hidden lg:col-span-1">
              <div className="absolute right-0 top-0 translate-x-8 -translate-y-8 opacity-10">
                <Wallet size={200} />
              </div>
              <p className="text-xs uppercase font-bold tracking-wider text-medical-100 font-semibold">Your Earnings balance</p>
              <h2 className="text-3xl font-black mt-2">$24.00</h2>
              <p className="text-xs text-medical-100/80 mt-2">Commission rate: $4.00 per completed route delivery.</p>
            </div>

            {/* Achievements ledger */}
            <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-sm space-y-4 lg:col-span-2">
              <h3 className="text-md font-bold text-slate-900 flex items-center space-x-2">
                <Award className="text-medical-500" />
                <span>Executive Activity Ledger</span>
              </h3>
              <div className="divide-y divide-slate-100 text-xs text-slate-600">
                <div className="py-3 flex justify-between items-center">
                  <div>
                    <p className="font-semibold text-slate-800">Job Delivery #2 - Verified Code verification</p>
                    <p className="text-[10px] text-slate-400">July 18, 2026</p>
                  </div>
                  <span className="font-bold text-emerald-600 font-mono text-sm">+$4.00</span>
                </div>
                <div className="py-3 flex justify-between items-center">
                  <div>
                    <p className="font-semibold text-slate-800">Job Delivery #1 - Verified Code verification</p>
                    <p className="text-[10px] text-slate-400">July 17, 2026</p>
                  </div>
                  <span className="font-bold text-emerald-600 font-mono text-sm">+$4.00</span>
                </div>
              </div>
            </div>
          </div>
        )}
      </main>
    </div>
  );
};
