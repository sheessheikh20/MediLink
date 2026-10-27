import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import { useAuth } from '../context/AuthContext';
import type { Role } from '../context/AuthContext';
import { Pill, User, Mail, Phone, Lock, ChevronRight, Check } from 'lucide-react';

const registerSchema = z.object({
  name: z.string().min(2, 'Name must be at least 2 characters'),
  email: z.string().email('Please enter a valid email address'),
  password: z.string().min(6, 'Password must be at least 6 characters'),
  phoneNumber: z.string().min(10, 'Enter a valid phone number'),
  role: z.enum(['PATIENT', 'OWNER', 'PHARMACIST', 'SUPPLIER', 'DELIVERY_PARTNER', 'DOCTOR', 'ADMIN']),
  
  // Patient fields
  dateOfBirth: z.string().optional(),
  gender: z.string().optional(),
  bloodGroup: z.string().optional(),
  medicalHistory: z.string().optional(),
  address: z.string().optional(),

  // Doctor fields
  specialization: z.string().optional(),
  licenseNumber: z.string().optional(),
  hospitalName: z.string().optional(),
  consultationFee: z.string().optional(),
  bio: z.string().optional(),

  // Supplier fields
  companyName: z.string().optional(),
  supplierLicenseNumber: z.string().optional(),
  supplierAddress: z.string().optional(),
  contactPerson: z.string().optional(),

  // Delivery fields
  vehicleNumber: z.string().optional(),
  deliveryLicenseNumber: z.string().optional(),
});

type RegisterInputs = z.infer<typeof registerSchema>;

export const Register: React.FC = () => {
  const { register: authRegister } = useAuth();
  const navigate = useNavigate();
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [successMsg, setSuccessMsg] = useState<string | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [step, setStep] = useState(1);

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm<RegisterInputs>({
    resolver: zodResolver(registerSchema),
    defaultValues: {
      role: 'PATIENT',
    },
  });

  const selectedRole = watch('role');

  const onSubmit = async (data: RegisterInputs) => {
    setErrorMsg(null);
    setIsSubmitting(true);
    try {
      // Map consultationFee to decimal float if applicable
      const payload: any = { ...data };
      if (payload.consultationFee) {
        payload.consultationFee = parseFloat(payload.consultationFee);
      }

      await authRegister(payload);
      setSuccessMsg('Account registered successfully! Redirecting to verification...');
      setTimeout(() => {
        navigate('/verify-email', { state: { email: data.email } });
      }, 2000);
    } catch (err: any) {
      setErrorMsg(err.message || 'Registration failed. Please review your details.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const nextStep = () => setStep(2);
  const prevStep = () => setStep(1);

  return (
    <div className="min-h-screen bg-slate-50 flex items-center justify-center p-6 md:p-12">
      <div className="max-w-2xl w-full bg-white p-8 md:p-10 rounded-3xl shadow-sm border border-slate-100 space-y-8">
        <div className="text-center">
          <div className="inline-flex items-center space-x-2 text-medical-600 mb-3">
            <Pill size={32} />
            <span className="text-xl font-bold tracking-tight">MediLink</span>
          </div>
          <h2 className="text-3xl font-extrabold text-slate-900 tracking-tight">Create your Workspace</h2>
          <p className="text-slate-500 mt-2">Join the connected healthcare platform today.</p>
        </div>

        {errorMsg && (
          <div className="bg-red-50 text-red-700 p-4 rounded-2xl border border-red-100 text-sm font-medium">
            {errorMsg}
          </div>
        )}

        {successMsg && (
          <div className="bg-emerald-50 text-emerald-700 p-4 rounded-2xl border border-emerald-100 text-sm font-medium">
            {successMsg}
          </div>
        )}

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          {step === 1 ? (
            /* Step 1: Base Info & Role Selection */
            <div className="space-y-5">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
                <div className="space-y-1.5">
                  <label className="text-sm font-semibold text-slate-700">Full Name</label>
                  <div className="relative">
                    <User className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                    <input
                      type="text"
                      placeholder="John Doe"
                      {...register('name')}
                      className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all placeholder:text-slate-400"
                    />
                  </div>
                  {errors.name && (
                    <p className="text-xs text-red-600 font-medium mt-1">{errors.name.message}</p>
                  )}
                </div>

                <div className="space-y-1.5">
                  <label className="text-sm font-semibold text-slate-700">Email Address</label>
                  <div className="relative">
                    <Mail className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                    <input
                      type="email"
                      placeholder="john@example.com"
                      {...register('email')}
                      className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all placeholder:text-slate-400"
                    />
                  </div>
                  {errors.email && (
                    <p className="text-xs text-red-600 font-medium mt-1">{errors.email.message}</p>
                  )}
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
                <div className="space-y-1.5">
                  <label className="text-sm font-semibold text-slate-700">Phone Number</label>
                  <div className="relative">
                    <Phone className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                    <input
                      type="text"
                      placeholder="1234567890"
                      {...register('phoneNumber')}
                      className="w-full pl-12 pr-4 py-3 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all placeholder:text-slate-400"
                    />
                  </div>
                  {errors.phoneNumber && (
                    <p className="text-xs text-red-600 font-medium mt-1">{errors.phoneNumber.message}</p>
                  )}
                </div>

                <div className="space-y-1.5">
                  <label className="text-sm font-semibold text-slate-700">Password</label>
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
              </div>

              <div className="space-y-2">
                <label className="text-sm font-semibold text-slate-700">Select Role</label>
                <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
                  {(['PATIENT', 'OWNER', 'DOCTOR', 'SUPPLIER', 'DELIVERY_PARTNER', 'ADMIN'] as Role[]).map((r) => (
                    <label
                      key={r}
                      className={`border rounded-xl p-3 flex flex-col items-center justify-center cursor-pointer transition-all ${
                        selectedRole === r
                          ? 'border-medical-500 bg-medical-50/50 text-medical-700 ring-2 ring-medical-500/10'
                          : 'border-slate-200 hover:border-slate-300 bg-white text-slate-600'
                      }`}
                    >
                      <input
                        type="radio"
                        value={r}
                        {...register('role')}
                        className="sr-only"
                      />
                      <span className="text-xs font-bold text-center tracking-wider">{r.replace('_', ' ')}</span>
                    </label>
                  ))}
                </div>
              </div>

              <button
                type="button"
                onClick={nextStep}
                className="w-full py-3 px-4 bg-medical-500 hover:bg-medical-600 text-white rounded-xl font-bold transition-all flex items-center justify-center space-x-2 shadow-md shadow-medical-500/10"
              >
                <span>Continue to Role Setup</span>
                <ChevronRight size={18} />
              </button>
            </div>
          ) : (
            /* Step 2: Role-Specific Forms */
            <div className="space-y-6">
              <h3 className="text-lg font-bold text-slate-900 border-b pb-2 flex items-center space-x-2">
                <span className="text-medical-500">◆</span>
                <span>{selectedRole.replace('_', ' ')} Fields Configuration</span>
              </h3>

              {/* Patient Fields */}
              {selectedRole === 'PATIENT' && (
                <div className="space-y-4">
                  <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Date of Birth</label>
                      <input
                        type="date"
                        {...register('dateOfBirth')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Gender</label>
                      <select
                        {...register('gender')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      >
                        <option value="">Select Gender</option>
                        <option value="Male">Male</option>
                        <option value="Female">Female</option>
                        <option value="Other">Other</option>
                      </select>
                    </div>
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Blood Group</label>
                      <input
                        type="text"
                        placeholder="O+"
                        {...register('bloodGroup')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                  </div>
                  <div className="space-y-1.5">
                    <label className="text-xs font-semibold text-slate-700">Medical History</label>
                    <textarea
                      placeholder="Describe any allergy, chronic disease, or current drug treatments..."
                      {...register('medicalHistory')}
                      rows={3}
                      className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                    ></textarea>
                  </div>
                  <div className="space-y-1.5">
                    <label className="text-xs font-semibold text-slate-700">Home Address</label>
                    <input
                      type="text"
                      placeholder="123 Health Ave, Medical City"
                      {...register('address')}
                      className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                    />
                  </div>
                </div>
              )}

              {/* Doctor Fields */}
              {selectedRole === 'DOCTOR' && (
                <div className="space-y-4">
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Specialization</label>
                      <input
                        type="text"
                        placeholder="e.g. Cardiology"
                        {...register('specialization')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Medical License Number</label>
                      <input
                        type="text"
                        placeholder="DOC123456"
                        {...register('licenseNumber')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                  </div>
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Hospital/Clinic Name</label>
                      <input
                        type="text"
                        placeholder="City General Hospital"
                        {...register('hospitalName')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Consultation Fee ($)</label>
                      <input
                        type="number"
                        placeholder="150"
                        {...register('consultationFee')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                  </div>
                  <div className="space-y-1.5">
                    <label className="text-xs font-semibold text-slate-700">Doctor Profile Bio</label>
                    <textarea
                      placeholder="Short professional introduction..."
                      {...register('bio')}
                      rows={3}
                      className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                    ></textarea>
                  </div>
                </div>
              )}

              {/* Supplier Fields */}
              {selectedRole === 'SUPPLIER' && (
                <div className="space-y-4">
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Company Name</label>
                      <input
                        type="text"
                        placeholder="MediCorp Pharma Supplies"
                        {...register('companyName')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Wholesale License Number</label>
                      <input
                        type="text"
                        placeholder="SUP78910"
                        {...register('supplierLicenseNumber')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                  </div>
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Contact Person Name</label>
                      <input
                        type="text"
                        placeholder="Robert Lang"
                        {...register('contactPerson')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Office/Warehouse Address</label>
                      <input
                        type="text"
                        placeholder="88 Logistics Blvd, Supply State"
                        {...register('supplierAddress')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                  </div>
                </div>
              )}

              {/* Delivery Fields */}
              {selectedRole === 'DELIVERY_PARTNER' && (
                <div className="space-y-4">
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Vehicle Number Plate</label>
                      <input
                        type="text"
                        placeholder="NY-9988-AB"
                        {...register('vehicleNumber')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                    <div className="space-y-1.5">
                      <label className="text-xs font-semibold text-slate-700">Commercial Driver License</label>
                      <input
                        type="text"
                        placeholder="DL-456789"
                        {...register('deliveryLicenseNumber')}
                        className="w-full px-4 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-slate-800 focus:outline-none focus:ring-2 focus:ring-medical-500/20 focus:border-medical-500 transition-all"
                      />
                    </div>
                  </div>
                </div>
              )}

              {/* Basic Roles (Owner, Admin, Pharmacist) */}
              {(selectedRole === 'OWNER' || selectedRole === 'PHARMACIST' || selectedRole === 'ADMIN') && (
                <p className="text-sm text-slate-400 italic">No extra configurations required for this role. Click complete below.</p>
              )}

              <div className="flex space-x-4 pt-4 border-t border-slate-100">
                <button
                  type="button"
                  onClick={prevStep}
                  className="w-1/2 py-3 px-4 bg-slate-100 hover:bg-slate-200 text-slate-700 rounded-xl font-bold transition-all text-center"
                >
                  Back
                </button>
                <button
                  type="submit"
                  disabled={isSubmitting}
                  className="w-1/2 py-3 px-4 bg-medical-500 hover:bg-medical-600 disabled:bg-slate-300 text-white rounded-xl font-bold transition-all flex items-center justify-center space-x-2 shadow-md shadow-medical-500/10"
                >
                  {isSubmitting ? (
                    <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin"></div>
                  ) : (
                    <>
                      <Check size={18} />
                      <span>Complete Setup</span>
                    </>
                  )}
                </button>
              </div>
            </div>
          )}
        </form>

        <div className="text-center text-sm text-slate-500 border-t border-slate-50 pt-4">
          <span>Already have an account? </span>
          <Link to="/login" className="font-semibold text-medical-600 hover:underline">
            Sign In
          </Link>
        </div>
      </div>
    </div>
  );
};
