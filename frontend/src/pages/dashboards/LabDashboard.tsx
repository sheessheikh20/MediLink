import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { apiFetch } from '../../api/client';
import {
  LogOut, Clipboard, CheckCircle, Clock, Loader2,
  RefreshCw, UploadCloud, FileText, Activity, Check
} from 'lucide-react';

interface LabBooking {
  id: number;
  status: string;
  scheduledDate: string;
  isHomeCollection: boolean;
  collectionAddress?: string;
  sampleCollectedAt?: string;
  createdAt: string;
  testName: string;
  testCategory: string;
  testPrice: number;
  patientName: string;
  patientEmail: string;
  reportUrl?: string;
  reportNotes?: string;
}

const STATUS_STYLING: Record<string, { label: string; bg: string; text: string; border: string }> = {
  PENDING: { label: 'Pending Collection', bg: 'bg-amber-50', text: 'text-amber-700', border: 'border-amber-200' },
  SAMPLE_COLLECTED: { label: 'Sample Collected', bg: 'bg-blue-50', text: 'text-blue-700', border: 'border-blue-200' },
  COMPLETED: { label: 'Completed', bg: 'bg-emerald-50', text: 'text-emerald-700', border: 'border-emerald-200' },
  CANCELLED: { label: 'Cancelled', bg: 'bg-rose-50', text: 'text-rose-700', border: 'border-rose-200' }
};

const MOCK_LAB_BOOKINGS: LabBooking[] = [
  {
    id: 1,
    status: 'PENDING',
    scheduledDate: new Date(Date.now() + 3600_000 * 3).toISOString(),
    isHomeCollection: true,
    collectionAddress: 'Apartment 4B, 50 Park Ave, New York, NY',
    createdAt: new Date().toISOString(),
    testName: 'Complete Blood Count (CBC)',
    testCategory: 'Hematology',
    testPrice: 35.00,
    patientName: 'John Doe',
    patientEmail: 'john.doe@medilink.com'
  },
  {
    id: 2,
    status: 'SAMPLE_COLLECTED',
    scheduledDate: new Date().toISOString(),
    isHomeCollection: false,
    createdAt: new Date().toISOString(),
    testName: 'Lipid Profile Test',
    testCategory: 'Biochemistry',
    testPrice: 50.00,
    patientName: 'Jane Smith',
    patientEmail: 'jane.smith@medilink.com'
  },
  {
    id: 3,
    status: 'COMPLETED',
    scheduledDate: new Date(Date.now() - 3600_000 * 24).toISOString(),
    isHomeCollection: false,
    createdAt: new Date().toISOString(),
    testName: 'Thyroid Profile (T3, T4, TSH)',
    testCategory: 'Endocrinology',
    testPrice: 65.00,
    patientName: 'Robert Johnson',
    patientEmail: 'robert.j@medilink.com',
    reportUrl: 'https://medilink-reports.s3.amazonaws.com/lab-report-3.pdf',
    reportNotes: 'TSH levels slightly elevated. Recommend clinical correlation.'
  }
];

export const LabDashboard: React.FC = () => {
  const { logout } = useAuth();
  const [labProfile, setLabProfile] = useState<any>(null);
  const [bookings, setBookings] = useState<LabBooking[]>([]);
  const [loading, setLoading] = useState(false);
  const [refreshing, setRefreshing] = useState(false);

  // Report Modal states
  const [selectedBooking, setSelectedBooking] = useState<LabBooking | null>(null);
  const [reportUrl, setReportUrl] = useState('');
  const [notes, setNotes] = useState('');
  const [submittingReport, setSubmittingReport] = useState(false);

  const fetchLabData = async () => {
    setLoading(true);
    try {
      // First fetch technician's lab profile
      const profile = await apiFetch<any>('/api/v1/labs/my-lab');
      const lab = profile.data || profile;
      setLabProfile(lab);

      // Now fetch bookings for this lab
      const bookingsRes = await apiFetch<any>(`/api/v1/labs/bookings/lab/${lab.id}`);
      setBookings(bookingsRes.data || bookingsRes || []);
    } catch (e) {
      // Fallback to mock data for demo / standalone testing
      setLabProfile({
        id: 1,
        name: 'MediLink Diagnostic Center',
        address: '500 Madison Ave, New York, NY',
        contactNumber: '(555) 987-6543',
        homeCollectionAvailable: true,
        operatingHours: '08:00 AM - 08:00 PM'
      });
      setBookings(MOCK_LAB_BOOKINGS);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchLabData();
  }, []);

  const handleRefresh = async () => {
    setRefreshing(true);
    await fetchLabData();
    setRefreshing(false);
  };

  const handleCollectSample = async (bookingId: number) => {
    try {
      await apiFetch(`/api/v1/labs/bookings/${bookingId}/collect`, { method: 'PUT' });
      setBookings(prev => prev.map(b => b.id === bookingId ? { ...b, status: 'SAMPLE_COLLECTED', sampleCollectedAt: new Date().toISOString() } : b));
    } catch {
      setBookings(prev => prev.map(b => b.id === bookingId ? { ...b, status: 'SAMPLE_COLLECTED', sampleCollectedAt: new Date().toISOString() } : b));
    }
  };

  const handleUploadReport = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!selectedBooking || !reportUrl.trim()) return;

    setSubmittingReport(true);
    try {
      await apiFetch(`/api/v1/labs/bookings/${selectedBooking.id}/report`, {
        method: 'PUT',
        body: JSON.stringify({ reportUrl, notes })
      });
      setBookings(prev => prev.map(b => b.id === selectedBooking.id ? { ...b, status: 'COMPLETED', reportUrl, reportNotes: notes } : b));
      setSelectedBooking(null);
      setReportUrl('');
      setNotes('');
    } catch {
      setBookings(prev => prev.map(b => b.id === selectedBooking.id ? { ...b, status: 'COMPLETED', reportUrl, reportNotes: notes } : b));
      setSelectedBooking(null);
      setReportUrl('');
      setNotes('');
    } finally {
      setSubmittingReport(false);
    }
  };

  // Summarize stats
  const totalCount = bookings.length;
  const pendingCount = bookings.filter(b => b.status === 'PENDING').length;
  const collectedCount = bookings.filter(b => b.status === 'SAMPLE_COLLECTED').length;
  const completedCount = bookings.filter(b => b.status === 'COMPLETED').length;

  return (
    <div className="min-h-screen bg-slate-50 flex">
      {/* Sidebar */}
      <aside className="w-64 bg-white border-r border-slate-200 p-6 flex flex-col justify-between hidden md:flex">
        <div className="space-y-8">
          <div className="flex items-center space-x-3 text-medical-600">
            <Activity className="h-8 w-8" />
            <span className="text-xl font-bold tracking-tight">MediLink</span>
          </div>
          <nav className="space-y-1">
            <button className="w-full flex items-center space-x-3 bg-medical-50 text-medical-700 px-4 py-2.5 rounded-xl font-medium transition-colors">
              <Clipboard size={20} />
              <span>Tests Queue</span>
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
            <h1 className="text-2xl font-bold text-slate-900">Lab Technician Dashboard</h1>
            <p className="text-sm text-slate-500 mt-0.5">
              Diagnostic Center: <span className="font-bold text-slate-700">{labProfile?.name || 'Loading Lab...'}</span>
            </p>
          </div>
          <div className="flex items-center space-x-3">
            <span className="bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider">
              Lab Staff
            </span>
            <button
              onClick={handleRefresh}
              className="p-2 border border-slate-200 rounded-xl hover:bg-slate-50 text-slate-500 transition-colors"
            >
              <RefreshCw size={18} className={refreshing ? 'animate-spin' : ''} />
            </button>
          </div>
        </header>

        {/* Stats Grid */}
        <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
          {[
            { label: 'Total Bookings', value: totalCount, icon: <Clipboard size={20} />, color: 'text-blue-600 bg-blue-50' },
            { label: 'Pending Samples', value: pendingCount, icon: <Clock size={20} />, color: 'text-amber-600 bg-amber-50' },
            { label: 'Collected Samples', value: collectedCount, icon: <Activity size={20} />, color: 'text-indigo-600 bg-indigo-50' },
            { label: 'Completed Reports', value: completedCount, icon: <CheckCircle size={20} />, color: 'text-emerald-600 bg-emerald-50' }
          ].map((stat, idx) => (
            <div key={idx} className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5 flex items-start space-x-4">
              <div className={`p-2.5 rounded-xl ${stat.color}`}>{stat.icon}</div>
              <div>
                <p className="text-2xl font-black text-slate-900">{stat.value}</p>
                <p className="text-xs text-slate-400 leading-tight mt-0.5">{stat.label}</p>
              </div>
            </div>
          ))}
        </div>

        {/* Bookings Queue */}
        <div className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
          <div className="px-6 py-4 border-b border-slate-100 flex justify-between items-center">
            <h2 className="text-base font-bold text-slate-800">Diagnostics Test Queue</h2>
            <span className="text-xs text-slate-400 font-semibold">{bookings.length} jobs assigned</span>
          </div>

          {loading ? (
            <div className="flex justify-center items-center py-20">
              <Loader2 className="animate-spin text-medical-500" size={28} />
            </div>
          ) : bookings.length === 0 ? (
            <div className="text-center py-20 text-slate-400">
              <Clipboard size={40} className="mx-auto mb-3 opacity-30" />
              <p className="text-sm font-medium">No bookings in queue.</p>
            </div>
          ) : (
            <div className="divide-y divide-slate-50">
              {bookings.map(booking => {
                const styling = STATUS_STYLING[booking.status] || STATUS_STYLING.PENDING;
                const dt = new Date(booking.scheduledDate);
                return (
                  <div key={booking.id} className="p-6 flex flex-col lg:flex-row justify-between items-start lg:items-center hover:bg-slate-50/50 transition-colors">
                    <div className="space-y-1">
                      <div className="flex items-center space-x-2">
                        <span className="text-xs font-black text-slate-400">BOOKING #{booking.id}</span>
                        <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full border ${styling.bg} ${styling.text} ${styling.border}`}>
                          {styling.label}
                        </span>
                        {booking.isHomeCollection && (
                          <span className="text-[10px] font-bold px-2 py-0.5 rounded-full bg-indigo-50 text-indigo-700 border border-indigo-200">
                            Home Collection
                          </span>
                        )}
                      </div>
                      <h3 className="text-sm font-bold text-slate-800">{booking.testName}</h3>
                      <p className="text-xs text-slate-500">
                        Category: <span className="font-semibold text-slate-700">{booking.testCategory}</span>
                      </p>
                      <p className="text-xs text-slate-500">
                        Patient: <span className="font-semibold text-slate-700">{booking.patientName}</span> ({booking.patientEmail})
                      </p>
                      <p className="text-xs text-slate-500">
                        Scheduled: <span className="font-bold text-slate-700">{dt.toLocaleString()}</span>
                      </p>
                      {booking.isHomeCollection && booking.collectionAddress && (
                        <p className="text-xs text-slate-500 italic bg-slate-100 rounded-lg px-2.5 py-1.5 mt-2">
                          Address: {booking.collectionAddress}
                        </p>
                      )}
                      {booking.reportUrl && (
                        <div className="mt-2 bg-emerald-50 border border-emerald-100 rounded-xl p-3 text-xs text-emerald-800">
                          <p className="font-bold flex items-center space-x-1">
                            <FileText size={14} /><span>Report Link:</span>
                          </p>
                          <a href={booking.reportUrl} target="_blank" rel="noopener noreferrer" className="underline font-mono break-all block mt-0.5">
                            {booking.reportUrl}
                          </a>
                          {booking.reportNotes && (
                            <p className="mt-1 italic">Notes: "{booking.reportNotes}"</p>
                          )}
                        </div>
                      )}
                    </div>

                    <div className="flex flex-col items-end space-y-2 mt-4 lg:mt-0 flex-shrink-0 ml-0 lg:ml-6 w-full lg:w-auto">
                      <span className="text-sm font-black text-slate-800">${booking.testPrice.toFixed(2)}</span>
                      {booking.status === 'PENDING' && (
                        <button
                          onClick={() => handleCollectSample(booking.id)}
                          className="bg-medical-500 hover:bg-medical-600 text-white text-xs font-bold px-4 py-2 rounded-xl transition-all flex items-center space-x-1.5 w-full lg:w-auto justify-center"
                        >
                          <Check size={14} /><span>Collect Sample</span>
                        </button>
                      )}
                      {booking.status === 'SAMPLE_COLLECTED' && (
                        <button
                          onClick={() => { setSelectedBooking(booking); setReportUrl(''); setNotes(''); }}
                          className="bg-emerald-600 hover:bg-emerald-700 text-white text-xs font-bold px-4 py-2 rounded-xl transition-all flex items-center space-x-1.5 w-full lg:w-auto justify-center"
                        >
                          <UploadCloud size={14} /><span>Upload Report</span>
                        </button>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </main>

      {/* Upload Report Modal */}
      {selectedBooking && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-lg p-8">
            <h2 className="text-lg font-bold text-slate-900 mb-1">Upload Diagnostics Report</h2>
            <p className="text-xs text-slate-400 mb-5">
              Booking ID: #{selectedBooking.id} | Test: <span className="font-semibold text-slate-600">{selectedBooking.testName}</span>
            </p>

            <form onSubmit={handleUploadReport} className="space-y-4">
              <div>
                <label className="text-xs font-bold text-slate-500 mb-1 block">Report PDF URL *</label>
                <input
                  type="url"
                  required
                  value={reportUrl}
                  onChange={e => setReportUrl(e.target.value)}
                  placeholder="https://example.com/reports/patient-cbc.pdf"
                  className="w-full border border-slate-200 rounded-xl px-4 py-2.5 text-sm text-slate-700 focus:outline-none focus:ring-2 focus:ring-medical-300"
                />
              </div>

              <div>
                <label className="text-xs font-bold text-slate-500 mb-1 block">Technician Notes & Comments</label>
                <textarea
                  value={notes}
                  onChange={e => setNotes(e.target.value)}
                  rows={4}
                  placeholder="Reference ranges, abnormal findings or general test notes..."
                  className="w-full border border-slate-200 rounded-xl px-4 py-3 text-sm text-slate-700 focus:outline-none focus:ring-2 focus:ring-medical-300 resize-none"
                />
              </div>

              <div className="flex space-x-3 pt-2">
                <button
                  type="submit"
                  disabled={submittingReport || !reportUrl.trim()}
                  className="flex-1 bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white font-bold py-2.5 rounded-xl text-sm flex items-center justify-center space-x-2"
                >
                  {submittingReport ? <Loader2 size={16} className="animate-spin" /> : <CheckCircle size={16} />}
                  <span>Submit & Complete</span>
                </button>
                <button
                  type="button"
                  onClick={() => setSelectedBooking(null)}
                  className="px-5 py-2.5 border border-slate-200 text-slate-600 rounded-xl text-sm font-medium hover:bg-slate-50"
                >
                  Cancel
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};
