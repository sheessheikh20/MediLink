import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Pill, Activity, LogIn, ChevronRight } from 'lucide-react';

export const Home: React.FC = () => {
  const navigate = useNavigate();

  const demoAccounts = [
    { role: 'Patient', email: 'patient@medilink.com', pass: 'patient123', color: 'bg-blue-50 text-blue-700 border-blue-100' },
    { role: 'Pharmacy Owner', email: 'owner@medilink.com', pass: 'owner123', color: 'bg-orange-50 text-orange-700 border-orange-100' },
    { role: 'Doctor', email: 'doctor@medilink.com', pass: 'doctor123', color: 'bg-emerald-50 text-emerald-700 border-emerald-100' },
    { role: 'Supplier', email: 'supplier@medilink.com', pass: 'supplier123', color: 'bg-purple-50 text-purple-700 border-purple-100' },
    { role: 'Delivery Partner', email: 'delivery@medilink.com', pass: 'delivery123', color: 'bg-indigo-50 text-indigo-700 border-indigo-100' },
    { role: 'Admin', email: 'admin@medilink.com', pass: 'admin123', color: 'bg-red-50 text-red-700 border-red-100' },
  ];

  return (
    <div className="min-h-screen bg-slate-50 flex flex-col justify-between">
      {/* Header */}
      <header className="max-w-7xl mx-auto w-full px-6 py-6 flex justify-between items-center bg-transparent">
        <div className="flex items-center space-x-2.5 text-medical-600">
          <Pill className="h-8 w-8" />
          <span className="text-xl font-bold tracking-tight">MediLink</span>
        </div>
        <button
          onClick={() => navigate('/login')}
          className="inline-flex items-center space-x-2 bg-medical-500 hover:bg-medical-600 text-white font-bold px-5 py-2.5 rounded-xl transition-all shadow-md shadow-medical-500/10"
        >
          <LogIn size={18} />
          <span>Console Login</span>
        </button>
      </header>

      {/* Hero Section */}
      <main className="max-w-7xl mx-auto w-full px-6 py-12 md:py-20 flex-1 flex flex-col items-center justify-center text-center space-y-12">
        <div className="space-y-6 max-w-3xl">
          <div className="inline-flex items-center space-x-2 bg-medical-50 border border-medical-100 text-medical-700 px-3.5 py-1.5 rounded-full text-xs font-semibold uppercase tracking-wider">
            <Activity size={14} className="animate-pulse" />
            <span>Smart Pharmacy Management System</span>
          </div>
          <h1 className="text-4xl md:text-6xl font-extrabold text-slate-900 tracking-tight leading-tight">
            Connecting Patients, Pharmacies, Doctors & Suppliers
          </h1>
          <p className="text-lg md:text-xl text-slate-500 max-w-2xl mx-auto leading-relaxed">
            MediLink is a modern healthcare integration platform designed to streamline medicine distribution, online reservations, digital prescriptions, and supply chain logistics.
          </p>
        </div>

        {/* Demo Roles Grid */}
        <div className="w-full max-w-4xl space-y-4">
          <h2 className="text-lg font-bold text-slate-700 uppercase tracking-widest text-center">Interactive Demo Credentials</h2>
          <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-4">
            {demoAccounts.map((account) => (
              <div
                key={account.role}
                className={`p-5 rounded-2xl border bg-white shadow-sm flex flex-col justify-between text-left hover:shadow-md transition-all cursor-pointer`}
                onClick={() => navigate('/login')}
              >
                <div>
                  <span className={`inline-block px-2.5 py-0.5 rounded-lg text-xs font-bold uppercase tracking-wider ${account.color} mb-3`}>
                    {account.role}
                  </span>
                  <p className="text-xs text-slate-400 font-medium">Username / Email</p>
                  <p className="text-sm font-semibold text-slate-800 break-all">{account.email}</p>
                  <p className="text-xs text-slate-400 font-medium mt-2">Password</p>
                  <p className="text-sm font-semibold text-slate-800">{account.pass}</p>
                </div>
                <div className="mt-4 pt-3 border-t border-slate-50 flex justify-between items-center text-medical-600 font-bold text-xs">
                  <span>Sign In As Demo</span>
                  <ChevronRight size={14} />
                </div>
              </div>
            ))}
          </div>
        </div>
      </main>

      {/* Footer */}
      <footer className="bg-white border-t border-slate-100 py-6 text-center text-slate-400 text-xs font-medium">
        <p>© 2026 MediLink Smart Pharmacy Network. Built with React, Spring Boot, & PostgreSQL.</p>
      </footer>
    </div>
  );
};
