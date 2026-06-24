import { Routes, Route } from 'react-router-dom';
import AppShell from './components/AppShell';
import TravellerHome from './pages/TravellerHome';
import BookingStatus from './pages/BookingStatus';
import ProviderDashboard from './pages/ProviderDashboard';
import ProviderOnboarding from './pages/ProviderOnboarding';
import AdminPanel from './pages/AdminPanel';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import LandingPage from './pages/LandingPage';
import { AuthLayout, RequireRole } from './components/RouteGuards';

export default function App() {
  return (
    <AppShell>
      <Routes>
        <Route path="/" element={<LandingPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage mode="traveller" />} />
        <Route path="/register/traveller" element={<RegisterPage mode="traveller" />} />
        <Route path="/register/provider" element={<RegisterPage mode="provider" />} />
        <Route element={<AuthLayout />}>
          <Route
            path="/traveller/*"
            element={
              <RequireRole role="TRAVELLER">
                <Routes>
                  <Route index element={<TravellerHome />} />
                  <Route path="bookings/:bookingId" element={<BookingStatus />} />
                </Routes>
              </RequireRole>
            }
          />
          <Route
            path="/provider/*"
            element={
              <RequireRole role="PROVIDER">
                <Routes>
                  <Route path="onboarding" element={<ProviderOnboarding />} />
                  <Route index element={<ProviderDashboard />} />
                </Routes>
              </RequireRole>
            }
          />
          <Route
            path="/admin/*"
            element={
              <RequireRole role="ADMIN">
                <AdminPanel />
              </RequireRole>
            }
          />
        </Route>
      </Routes>
    </AppShell>
  );
}
