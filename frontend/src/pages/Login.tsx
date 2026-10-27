import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import { useAuth } from '../context/AuthContext';
import { Pill, Activity, ShieldCheck, Mail, Lock, LogIn } from 'lucide-react';

const loginSchema = z.object({
  email: z.string().email('Please enter a valid email address'),
  password: z.string().min(1, 'Password is required'),
});

type LoginInputs = z.infer<typeof loginSchema>;

export const Login: React.FC = () => {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<LoginInputs>({
    resolver: zodResolver(loginSchema),
  });

  const onSubmit = async (data: LoginInputs) => {
    setErrorMsg(null);
    setIsSubmitting(true);
    try {
      await login(data.email, data.password);
      // Retrieve stored user to redirect correctly
      const userStr = localStorage.getItem('user');
      if (userStr) {
        const user = JSON.parse(userStr);
        switch (user.role) {
          case 'PATIENT':
            navigate('/dashboard/patient');
            break;
          case 'OWNER':
            navigate('/dashboard/owner');
            break;
          case 'DOCTOR':
            navigate('/dashboard/doctor');
            break;
          case 'SUPPLIER':
            navigate('/dashboard/supplier');
            break;
          case 'DELIVERY_PARTNER':
            navigate('/dashboard/delivery');
            break;
          case 'ADMIN':
            navigate('/dashboard/admin');
            break;
          default:
            navigate('/dashboard/patient');
        }
      }
    } catch (err: any) {
      setErrorMsg(err.message || 'Login failed. Please check your credentials.');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="min-h-screen flex bg-slate-50">
      {/* Brand Side */}
      <div className="hidden lg:flex lg:w-1/2 bg-gradient-to-tr from-medical-800 to-medical-500 p-12 text-white flex-col justify-between relative overflow-hidden">
        {/* Soft Background circles */}
        <div className="absolute top-0 right-0 w-[500px] h-[500px] bg-white/10 rounded-full blur-3xl -translate-y-1/2 translate-x-1/3"></div>
        
        <div className="flex items-center space-x-3 relative z-10">
          <Pill className="h-10 w-10 animate-float" />
          <span className="text-2xl font-bold tracking-tight">MediLink</span>
        </div>

        <div className="space-y-6 relative z-10">
          <h1 className="text-5xl font-extrabold tracking-tight leading-tight">
            Connecting Healthcare, <br />Simplifying Pharmacy.
          </h1>
          <p className="text-lg text-medical-100 max-w-md">
            Order medicines, reserve prescriptions online, consult doctors, and manage inventories in one collaborative healthcare portal.
          </p>
        </div>

        <div className="flex items-center space-x-6 text-medical-200 relative z-10 text-sm">
          <div className="flex items-center space-x-1">
            <Activity className="h-5 w-5" />
            <span>24/7 Monitoring</span>
          </div>
          <div className="flex items-center space-x-1">
            <ShieldCheck className="h-5 w-5" />
            <span>Secure Data encryption</span>
          </div>
        </div>
      </div>

      {/* Form Side */}
      <div className="w-full lg:w-1/2 flex items-center justify-center p-6 md:p-12">
        <div className="max-w-md w-full space-y-8 bg-white p-8 md:p-10 rounded-3xl shadow-sm border border-slate-100">
          <div className="text-center lg:text-left">
            <h2 className="text-3xl font-extrabold text-slate-900 tracking-tight">Welcome Back</h2>
            <p className="text-slate-500 mt-2">Sign in to manage your health workspace.</p>
          </div>

          {errorMsg && (
            <div className="bg-red-50 text-red-700 p-4 rounded-2xl border border-red-100 text-sm font-medium">
              {errorMsg}
            </div>
          )}

          <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
            <div className="space-y-1.5">
              <label className="text-sm font-semibold text-slate-700">Email Address</label>
              <div className="relative">
                <Mail className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input
                  type="email"
                  placeholder="name@medilink.com"
                  {...register('email')}
                  className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all placeholder:text-slate-400"
                />
              </div>
              {errors.email && (
                <p className="text-xs text-red-600 font-medium mt-1">{errors.email.message}</p>
              )}
            </div>

            <div className="space-y-1.5">
              <div className="flex justify-between items-center">
                <label className="text-sm font-semibold text-slate-700">Password</label>
                <Link to="/forgot-password" className="text-xs font-semibold text-medical-600 hover:underline">Forgot password?</Link>
              </div>
              <div className="relative">
                <Lock className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input
                  type="password"
                  placeholder="••••••••"
                  {...register('password')}
                  className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all placeholder:text-slate-400"
                />
              </div>
              {errors.password && (
                <p className="text-xs text-red-600 font-medium mt-1">{errors.password.message}</p>
              )}
            </div>

            <button
              type="submit"
              disabled={isSubmitting}
              className="w-full py-3 px-4 bg-medical-500 hover:bg-medical-600 disabled:bg-slate-300 text-white rounded-xl font-bold transition-all shadow-md shadow-medical-500/10 flex items-center justify-center space-x-2 mt-4"
            >
              {isSubmitting ? (
                <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
              ) : (
                <>
                  <LogIn size={18} />
                  <span>Sign In</span>
                </>
              )}
            </button>
          </form>

          <div className="text-center text-sm text-slate-500">
            <span>Don't have an account? </span>
            <Link to="/register" className="font-semibold text-medical-600 hover:underline">
              Create an account
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};
