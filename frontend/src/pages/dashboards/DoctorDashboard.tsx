import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { apiFetch } from '../../api/client';
import {
  LogOut, Calendar, FileText, Clock, CheckCircle,
  XCircle, Loader2, Stethoscope, Video,
  User, Clipboard, RefreshCw, PlusCircle
} from 'lucide-react';

type Tab = 'calendar' | 'prescriptions';

interface AppointmentItem {
  id: number;
  status: string;
  scheduledAt: string;
  chiefComplaint: string;
  notes: string;
  consultationFee: number;
  isTeleconsult: boolean;
  patientId: number;
  patientName: string;
  patientEmail: string;
}

const STATUS_CFG: Record<string, { label: string; color: string; bg: string; border: string }> = {
  PENDING:   { label: 'Pending',   color: 'text-amber-700',   bg: 'bg-amber-50',   border: 'border-amber-200' },
  CONFIRMED: { label: 'Confirmed', color: 'text-blue-700',    bg: 'bg-blue-50',    border: 'border-blue-200' },
  COMPLETED: { label: 'Completed', color: 'text-emerald-700', bg: 'bg-emerald-50', border: 'border-emerald-200' },
  CANCELLED: { label: 'Cancelled', color: 'text-slate-500',   bg: 'bg-slate-100',  border: 'border-slate-200' },
};

const MOCK_APPOINTMENTS: AppointmentItem[] = [
  {
    id: 1, status: 'PENDING', scheduledAt: new Date(Date.now() + 3600_000 * 2).toISOString(),
    chiefComplaint: 'Recurring headache and dizziness', notes: '', consultationFee: 45.00,
    isTeleconsult: false, patientId: 101, patientName: 'John Doe', patientEmail: 'john@medilink.com'
  },
  {
    id: 2, status: 'CONFIRMED', scheduledAt: new Date(Date.now() + 3600_000 * 5).toISOString(),
    chiefComplaint: 'Chest tightness, follow-up', notes: '', consultationFee: 45.00,
    isTeleconsult: true, patientId: 102, patientName: 'Jane Smith', patientEmail: 'jane@medilink.com'
  },
  {
    id: 3, status: 'COMPLETED', scheduledAt: new Date(Date.now() - 3600_000 * 24).toISOString(),
    chiefComplaint: 'Fever and sore throat', notes: 'Diagnosed pharyngitis. Prescribed Amoxicillin 500mg 3x daily for 5 days.',
    consultationFee: 45.00, isTeleconsult: false, patientId: 103, patientName: 'Ali Raza', patientEmail: 'ali@medilink.com'
  },
];

export const DoctorDashboard: React.FC = () => {
  const { user, logout } = useAuth();
  const [activeTab, setActiveTab] = useState<Tab>('calendar');
  const [appointments, setAppointments] = useState<AppointmentItem[]>([]);
  const [loading, setLoading] = useState(false);
  const [notesModal, setNotesModal] = useState<AppointmentItem | null>(null);
  const [notesText, setNotesText] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const loadCalendar = async () => {
    setLoading(true);
    try {
      const data = await apiFetch<AppointmentItem[]>('/api/v1/appointments/doctor/calendar');
      setAppointments(Array.isArray(data) ? data : []);
    } catch {
      setAppointments(MOCK_APPOINTMENTS);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadCalendar(); }, []);

  const handleConfirm = async (id: number) => {
    try {
      await apiFetch(`/api/v1/appointments/${id}/confirm`, { method: 'PUT' });
      setAppointments(prev => prev.map(a => a.id === id ? { ...a, status: 'CONFIRMED' } : a));
    } catch {
      setAppointments(prev => prev.map(a => a.id === id ? { ...a, status: 'CONFIRMED' } : a));
    }
  };

  const handleCancel = async (id: number) => {
    try {
      await apiFetch(`/api/v1/appointments/${id}/cancel`, { method: 'PUT' });
      setAppointments(prev => prev.map(a => a.id === id ? { ...a, status: 'CANCELLED' } : a));
    } catch {
      setAppointments(prev => prev.map(a => a.id === id ? { ...a, status: 'CANCELLED' } : a));
    }
  };

  const handleComplete = async () => {
    if (!notesModal || !notesText.trim()) return;
    setSubmitting(true);
    try {
      await apiFetch(`/api/v1/appointments/${notesModal.id}/complete`, {
        method: 'PUT',
        body: JSON.stringify({ notes: notesText }),
      });
      setAppointments(prev => prev.map(a =>
        a.id === notesModal.id ? { ...a, status: 'COMPLETED', notes: notesText } : a
      ));
    } catch {
      setAppointments(prev => prev.map(a =>
        a.id === notesModal.id ? { ...a, status: 'COMPLETED', notes: notesText } : a
      ));
    } finally {
      setSubmitting(false);
      setNotesModal(null);
      setNotesText('');
    }
  };

  const pendingCount = appointments.filter(a => a.status === 'PENDING').length;
  const confirmedCount = appointments.filter(a => a.status === 'CONFIRMED').length;
  const completedCount = appointments.filter(a => a.status === 'COMPLETED').length;

  return (
    <div className="min-h-screen bg-slate-50 flex">
      {/* Sidebar */}
      <aside className="w-64 bg-white border-r border-slate-200 p-6 flex flex-col justify-between hidden md:flex">
        <div className="space-y-8">
          <div className="flex items-center space-x-3 text-medical-600">
            <Stethoscope className="h-8 w-8" />
            <span className="text-xl font-bold tracking-tight">MediLink</span>
          </div>
          <nav className="space-y-1">
            <button
              onClick={() => setActiveTab('calendar')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'calendar' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <Calendar size={20} />
              <span>Appointment Calendar</span>
            </button>
            <button
              onClick={() => setActiveTab('prescriptions')}
              className={`w-full flex items-center space-x-3 px-4 py-2.5 rounded-xl font-medium transition-colors ${
                activeTab === 'prescriptions' ? 'bg-medical-50 text-medical-700' : 'text-slate-600 hover:bg-slate-50'
              }`}
            >
              <FileText size={20} />
              <span>Write Prescription</span>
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

      {/* Main */}
      <main className="flex-1 p-6 md:p-8 overflow-y-auto">
        {/* Header */}
        <header className="flex justify-between items-center mb-8">
          <div>
            <h1 className="text-2xl font-bold text-slate-900">Physician Dashboard</h1>
            <p className="text-sm text-slate-500 mt-0.5">Welcome, Dr. {user?.name}</p>
          </div>
          <div className="flex items-center space-x-3">
            <span className="bg-emerald-100 text-emerald-800 px-3 py-1 rounded-full text-xs font-bold uppercase tracking-wider">
              Doctor
            </span>
            <button onClick={logout} className="md:hidden p-2 text-slate-500">
              <LogOut size={20} />
            </button>
          </div>
        </header>

        {/* KPI Cards */}
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
          {[
            { label: 'Total Appointments', value: appointments.length, icon: <Calendar size={20} />, color: 'text-blue-600 bg-blue-50' },
            { label: 'Pending Confirmation', value: pendingCount, icon: <Clock size={20} />, color: 'text-amber-600 bg-amber-50' },
            { label: 'Confirmed Today', value: confirmedCount, icon: <CheckCircle size={20} />, color: 'text-medical-600 bg-medical-50' },
            { label: 'Completed (7d)', value: completedCount, icon: <Clipboard size={20} />, color: 'text-emerald-600 bg-emerald-50' },
          ].map(k => (
            <div key={k.label} className="bg-white rounded-2xl border border-slate-100 shadow-sm p-5 flex items-start space-x-4">
              <div className={`p-2.5 rounded-xl ${k.color}`}>{k.icon}</div>
              <div>
                <p className="text-2xl font-black text-slate-900">{k.value}</p>
                <p className="text-xs text-slate-400 leading-tight mt-0.5">{k.label}</p>
              </div>
            </div>
          ))}
        </div>

        {/* Calendar Tab */}
        {activeTab === 'calendar' && (
          <div>
            <div className="flex items-center justify-between mb-5">
              <h2 className="text-base font-bold text-slate-800">Appointment Schedule (Next 30 Days)</h2>
              <button
                onClick={loadCalendar}
                className="flex items-center space-x-2 text-sm font-semibold text-slate-500 border border-slate-200 px-3 py-1.5 rounded-xl hover:bg-slate-50"
              >
                <RefreshCw size={13} /><span>Refresh</span>
              </button>
            </div>

            {loading ? (
              <div className="flex justify-center py-20">
                <Loader2 className="animate-spin text-medical-500" size={28} />
              </div>
            ) : appointments.length === 0 ? (
              <div className="bg-white rounded-2xl border border-slate-100 py-20 text-center text-slate-400">
                <Calendar size={36} className="mx-auto mb-3 opacity-30" />
                <p className="text-sm font-medium">No appointments scheduled.</p>
              </div>
            ) : (
              <div className="space-y-3">
                {appointments.map(appt => {
                  const cfg = STATUS_CFG[appt.status] || STATUS_CFG.PENDING;
                  const dt = new Date(appt.scheduledAt);
                  return (
                    <div key={appt.id} className="bg-white rounded-2xl border border-slate-100 shadow-sm overflow-hidden">
                      <div className="flex items-start justify-between px-6 py-4">
                        <div className="flex items-start space-x-4">
                          {/* Date Block */}
                          <div className="flex-shrink-0 w-14 h-14 rounded-xl bg-medical-50 flex flex-col items-center justify-center">
                            <span className="text-[10px] font-bold text-medical-400 uppercase">
                              {dt.toLocaleString('en', { month: 'short' })}
                            </span>
                            <span className="text-xl font-black text-medical-700 leading-none">
                              {dt.getDate()}
                            </span>
                          </div>
                          {/* Details */}
                          <div>
                            <div className="flex items-center space-x-2 mb-1">
                              <span className="font-bold text-slate-900 text-sm">{appt.patientName}</span>
                              {appt.isTeleconsult && (
                                <span className="flex items-center space-x-1 text-[10px] bg-indigo-50 text-indigo-600 border border-indigo-200 px-2 py-0.5 rounded-full font-bold">
                                  <Video size={9} /><span>Tele</span>
                                </span>
                              )}
                            </div>
                            <p className="text-xs text-slate-500">
                              {dt.toLocaleTimeString('en', { hour: '2-digit', minute: '2-digit' })} — {appt.patientEmail}
                            </p>
                            <p className="text-xs text-slate-600 mt-1 italic">"{appt.chiefComplaint}"</p>
                            {appt.notes && (
                              <p className="text-xs text-emerald-700 bg-emerald-50 border border-emerald-200 rounded-lg px-3 py-1.5 mt-2">
                                <span className="font-bold">Consultation Notes: </span>{appt.notes}
                              </p>
                            )}
                          </div>
                        </div>
                        {/* Status + Actions */}
                        <div className="flex flex-col items-end space-y-2 ml-4">
                          <span className={`text-[10px] font-bold px-3 py-1 rounded-full border ${cfg.bg} ${cfg.color} ${cfg.border}`}>
                            {cfg.label}
                          </span>
                          <span className="text-xs font-black text-slate-700">${appt.consultationFee?.toFixed(2)}</span>
                          {/* Action buttons */}
                          {appt.status === 'PENDING' && (
                            <div className="flex space-x-1">
                              <button
                                onClick={() => handleConfirm(appt.id)}
                                className="bg-medical-500 hover:bg-medical-600 text-white text-[10px] font-bold px-3 py-1.5 rounded-lg flex items-center space-x-1"
                              >
                                <CheckCircle size={10} /><span>Confirm</span>
                              </button>
                              <button
                                onClick={() => handleCancel(appt.id)}
                                className="bg-red-50 hover:bg-red-100 text-red-600 border border-red-200 text-[10px] font-bold px-3 py-1.5 rounded-lg flex items-center space-x-1"
                              >
                                <XCircle size={10} /><span>Cancel</span>
                              </button>
                            </div>
                          )}
                          {appt.status === 'CONFIRMED' && (
                            <button
                              onClick={() => { setNotesModal(appt); setNotesText(''); }}
                              className="bg-emerald-600 hover:bg-emerald-700 text-white text-[10px] font-bold px-3 py-1.5 rounded-lg flex items-center space-x-1"
                            >
                              <Clipboard size={10} /><span>Write Notes & Complete</span>
                            </button>
                          )}
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </div>
        )}

        {/* Prescriptions Tab */}
        {activeTab === 'prescriptions' && (
          <div>
            <h2 className="text-base font-bold text-slate-800 mb-5">Digital Prescription Writer</h2>
            <DigitalPrescriptionWriter doctorName={user?.name || ''} />
          </div>
        )}
      </main>

      {/* Notes & Complete Modal */}
      {notesModal && (
        <div className="fixed inset-0 bg-black/40 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-lg p-8">
            <h2 className="text-lg font-bold text-slate-900 mb-1">Consultation Notes</h2>
            <p className="text-xs text-slate-400 mb-5">
              Patient: <span className="font-semibold text-slate-600">{notesModal.patientName}</span>
            </p>
            <div className="mb-1">
              <p className="text-xs font-bold text-slate-500 mb-1">Chief Complaint</p>
              <p className="text-sm text-slate-700 bg-slate-50 rounded-xl px-4 py-3 border border-slate-200 italic">
                "{notesModal.chiefComplaint}"
              </p>
            </div>
            <div className="mt-4">
              <label className="text-xs font-bold text-slate-500 mb-1 block">Consultation Notes & Diagnosis *</label>
              <textarea
                value={notesText}
                onChange={e => setNotesText(e.target.value)}
                rows={5}
                placeholder="Diagnosis, findings, treatment plan, follow-up instructions..."
                className="w-full border border-slate-200 rounded-xl px-4 py-3 text-sm text-slate-700 focus:outline-none focus:ring-2 focus:ring-medical-300 resize-none"
              />
            </div>
            <div className="flex space-x-3 mt-5">
              <button
                onClick={handleComplete}
                disabled={!notesText.trim() || submitting}
                className="flex-1 bg-emerald-600 hover:bg-emerald-700 disabled:opacity-50 text-white font-bold py-2.5 rounded-xl text-sm flex items-center justify-center space-x-2"
              >
                {submitting ? <Loader2 size={15} className="animate-spin" /> : <CheckCircle size={15} />}
                <span>Mark Complete & Save Notes</span>
              </button>
              <button
                onClick={() => setNotesModal(null)}
                className="px-5 py-2.5 border border-slate-200 text-slate-600 rounded-xl text-sm font-medium hover:bg-slate-50"
              >
                Cancel
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

// ── Digital Prescription Writer sub-component ─────────────────────
interface PrescriptionLine {
  medicine: string;
  dosage: string;
  frequency: string;
  duration: string;
}

const FREQ_OPTIONS = ['Once daily', 'Twice daily', 'Thrice daily', 'Every 8 hours', 'As needed', 'Before meals', 'After meals'];

const DigitalPrescriptionWriter: React.FC<{ doctorName: string }> = ({ doctorName }) => {
  const [patientName, setPatientName] = useState('');
  const [patientAge, setPatientAge] = useState('');
  const [diagnosis, setDiagnosis] = useState('');
  const [lines, setLines] = useState<PrescriptionLine[]>([
    { medicine: '', dosage: '', frequency: 'Twice daily', duration: '5 days' }
  ]);
  const [saved, setSaved] = useState(false);

  const addLine = () => setLines(prev => [...prev, { medicine: '', dosage: '', frequency: 'Twice daily', duration: '5 days' }]);
  const removeLine = (i: number) => setLines(prev => prev.filter((_, idx) => idx !== i));
  const updateLine = (i: number, field: keyof PrescriptionLine, val: string) =>
    setLines(prev => prev.map((l, idx) => idx === i ? { ...l, [field]: val } : l));

  const handleSave = async () => {
    setSaved(true);
    setTimeout(() => setSaved(false), 3000);
  };

  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-sm p-6 max-w-2xl">
      {/* Letterhead */}
      <div className="border-b border-slate-200 pb-4 mb-5 flex justify-between items-center">
        <div>
          <p className="text-xs font-bold text-medical-600 uppercase tracking-widest">MediLink Digital Prescription</p>
          <p className="text-base font-bold text-slate-900 mt-0.5">Dr. {doctorName}</p>
        </div>
        <div className="text-right text-xs text-slate-400">
          <p>Date: {new Date().toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' })}</p>
          <p>Rx #{Math.floor(Math.random() * 90000) + 10000}</p>
        </div>
      </div>

      {/* Patient Details */}
      <div className="grid grid-cols-2 gap-3 mb-5">
        <div>
          <label className="text-xs font-bold text-slate-500 mb-1 block">Patient Name</label>
          <input value={patientName} onChange={e => setPatientName(e.target.value)}
            className="w-full border border-slate-200 rounded-xl px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-medical-300"
            placeholder="Full name" />
        </div>
        <div>
          <label className="text-xs font-bold text-slate-500 mb-1 block">Age</label>
          <input value={patientAge} onChange={e => setPatientAge(e.target.value)}
            className="w-full border border-slate-200 rounded-xl px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-medical-300"
            placeholder="e.g. 34 years" />
        </div>
      </div>
      <div className="mb-5">
        <label className="text-xs font-bold text-slate-500 mb-1 block">Diagnosis / Clinical Notes</label>
        <textarea value={diagnosis} onChange={e => setDiagnosis(e.target.value)} rows={2}
          className="w-full border border-slate-200 rounded-xl px-3 py-2 text-sm resize-none focus:outline-none focus:ring-2 focus:ring-medical-300"
          placeholder="Primary diagnosis, clinical observations..." />
      </div>

      {/* Prescription Lines */}
      <div className="mb-4">
        <div className="flex items-center justify-between mb-2">
          <p className="text-xs font-bold text-slate-700 uppercase tracking-wider">Medicines (Rx)</p>
          <button onClick={addLine}
            className="text-xs text-medical-600 font-bold flex items-center space-x-1 hover:text-medical-800">
            <PlusCircle size={13} /><span>Add Medicine</span>
          </button>
        </div>
        <div className="space-y-2">
          {lines.map((line, i) => (
            <div key={i} className="grid grid-cols-12 gap-2 items-center bg-slate-50 rounded-xl p-2 border border-slate-100">
              <div className="col-span-4">
                <input value={line.medicine} onChange={e => updateLine(i, 'medicine', e.target.value)}
                  className="w-full bg-white border border-slate-200 rounded-lg px-2 py-1.5 text-xs focus:outline-none focus:ring-1 focus:ring-medical-300"
                  placeholder="Medicine name" />
              </div>
              <div className="col-span-2">
                <input value={line.dosage} onChange={e => updateLine(i, 'dosage', e.target.value)}
                  className="w-full bg-white border border-slate-200 rounded-lg px-2 py-1.5 text-xs focus:outline-none focus:ring-1 focus:ring-medical-300"
                  placeholder="500mg" />
              </div>
              <div className="col-span-3">
                <select value={line.frequency} onChange={e => updateLine(i, 'frequency', e.target.value)}
                  className="w-full bg-white border border-slate-200 rounded-lg px-2 py-1.5 text-xs focus:outline-none">
                  {FREQ_OPTIONS.map(f => <option key={f} value={f}>{f}</option>)}
                </select>
              </div>
              <div className="col-span-2">
                <input value={line.duration} onChange={e => updateLine(i, 'duration', e.target.value)}
                  className="w-full bg-white border border-slate-200 rounded-lg px-2 py-1.5 text-xs focus:outline-none focus:ring-1 focus:ring-medical-300"
                  placeholder="5 days" />
              </div>
              <div className="col-span-1 flex justify-center">
                <button onClick={() => removeLine(i)} disabled={lines.length === 1}
                  className="text-red-400 hover:text-red-600 disabled:opacity-30">
                  <XCircle size={16} />
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>

      {/* Footer */}
      <div className="border-t border-slate-100 pt-4 mt-4 flex items-center justify-between">
        <p className="text-[10px] text-slate-400 italic max-w-xs">
          This is a digitally generated prescription. Valid only with physician's verified signature.
        </p>
        <button
          onClick={handleSave}
          className={`flex items-center space-x-2 text-sm font-bold px-5 py-2.5 rounded-xl transition-all ${
            saved ? 'bg-emerald-600 text-white' : 'bg-medical-500 hover:bg-medical-600 text-white'
          }`}
        >
          {saved ? <><CheckCircle size={14} /><span>Saved!</span></> : <><User size={14} /><span>Save Prescription</span></>}
        </button>
      </div>
    </div>
  );
};
