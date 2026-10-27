import React from 'react';
import { Link } from 'react-router-dom';
import { ShieldAlert, ArrowLeft } from 'lucide-react';

export const Unauthorized: React.FC = () => {
  return (
    <div className="min-h-screen flex items-center justify-center bg-slate-50 px-4">
      <div className="max-w-md w-full text-center space-y-6 bg-white p-8 rounded-2xl shadow-sm border border-slate-100">
        <div className="inline-flex p-4 bg-red-50 text-red-500 rounded-full animate-pulse">
          <ShieldAlert size={48} />
        </div>
        <h1 className="text-3xl font-extrabold text-slate-900 tracking-tight">Access Denied</h1>
        <p className="text-slate-500">
          Your current account role does not have authorization to view this resource. If you believe this is an error, please contact your administrator.
        </p>
        <div className="pt-4">
          <Link
            to="/login"
            className="inline-flex items-center space-x-2 bg-slate-950 text-white px-5 py-2.5 rounded-xl font-medium hover:bg-slate-900 transition-colors"
          >
            <ArrowLeft size={18} />
            <span>Back to Login</span>
          </Link>
        </div>
      </div>
    </div>
  );
};
