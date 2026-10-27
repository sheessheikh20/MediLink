import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ProtectedRoute } from './components/ProtectedRoute';
import { Home } from './pages/Home';
import { Login } from './pages/Login';
import { Register } from './pages/Register';
import { Unauthorized } from './pages/Unauthorized';
import { VerifyEmail } from './pages/VerifyEmail';
import { ForgotPassword } from './pages/ForgotPassword';
import { PatientDashboard } from './pages/dashboards/PatientDashboard';
import { OwnerDashboard } from './pages/dashboards/OwnerDashboard';
import { DoctorDashboard } from './pages/dashboards/DoctorDashboard';
import { SupplierDashboard } from './pages/dashboards/SupplierDashboard';
import { DeliveryDashboard } from './pages/dashboards/DeliveryDashboard';
import { AdminDashboard } from './pages/dashboards/AdminDashboard';
import { LabDashboard } from './pages/dashboards/LabDashboard';
import { AiChatWidget } from './components/AiChatWidget';

function AppContent() {
  const { isAuthenticated } = useAuth();
  return (
    <>
      <Router>
        <Routes>
          {/* Public Routes */}
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/verify-email" element={<VerifyEmail />} />
          <Route path="/forgot-password" element={<ForgotPassword />} />
          <Route path="/unauthorized" element={<Unauthorized />} />

          {/* Role Protected Dashboards */}
          <Route
            path="/dashboard/patient"
            element={
              <ProtectedRoute allowedRoles={['PATIENT']}>
                <PatientDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard/owner"
            element={
              <ProtectedRoute allowedRoles={['OWNER']}>
                <OwnerDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard/doctor"
            element={
              <ProtectedRoute allowedRoles={['DOCTOR']}>
                <DoctorDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard/supplier"
            element={
              <ProtectedRoute allowedRoles={['SUPPLIER']}>
                <SupplierDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard/delivery"
            element={
              <ProtectedRoute allowedRoles={['DELIVERY_PARTNER']}>
                <DeliveryDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard/admin"
            element={
              <ProtectedRoute allowedRoles={['ADMIN']}>
                <AdminDashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/dashboard/lab"
            element={
              <ProtectedRoute allowedRoles={['ADMIN', 'OWNER']}>
                <LabDashboard />
              </ProtectedRoute>
            }
          />

          {/* Fallback */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </Router>

      {/* AI Chat Widget — visible to all authenticated users */}
      {isAuthenticated && <AiChatWidget />}
    </>
  );
}

function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}

export default App;
