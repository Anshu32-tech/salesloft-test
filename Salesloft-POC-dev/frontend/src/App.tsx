import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import LoginPage from './pages/LoginPage'
import SignupPage from './pages/SignupPage'
import ManagerDashboardPage from './pages/ManagerDashboardPage'
import MySchedulePage from './pages/MySchedulePage'
import StaffManagementPage from './pages/StaffManagementPage'
import ShiftManagementPage from './pages/ShiftManagementPage'
import WeeklyRosterPage from './pages/WeeklyRosterPage'
import ShiftRequestPage from './pages/ShiftRequestPage'
import ManagerRequestReviewPage from './pages/ManagerRequestReviewPage'
import AuditHistoryPage from './pages/AuditHistoryPage'
import AccessDeniedPage from './pages/AccessDeniedPage'
import SessionExpiredPage from './pages/SessionExpiredPage'
import LaborLawRulesPage from './pages/LaborLawRulesPage'
import ReferenceDataPage from './pages/ReferenceDataPage'
import ExportPage from './pages/ExportPage'
import ShiftRequestHistory from './components/ShiftRequestHistory'
import ProtectedRoute from './components/ProtectedRoute'
import AuthGuard from './components/AuthGuard'
import AppShell from './components/AppShell'
import ErrorBoundary from './components/ErrorBoundary'
import WorkspaceErrorBoundary from './components/WorkspaceErrorBoundary'
import { useAuth } from './hooks/useAuth'
import { useTelemetry } from './hooks/useTelemetry'

function App() {
  const { isAuthenticated, user } = useAuth()
  useTelemetry({ trackPageLoad: true })

  return (
    <ErrorBoundary>
      <BrowserRouter>
        <AuthGuard>
          <Routes>
            <Route
              path="/login"
              element={
                isAuthenticated ? (
                  <Navigate to={user?.role === 'FACILITY_MANAGER' ? '/dashboard' : '/my-schedule'} replace />
                ) : (
                  <LoginPage />
                )
              }
            />

            <Route
              path="/signup"
              element={
                isAuthenticated ? (
                  <Navigate to={user?.role === 'FACILITY_MANAGER' ? '/dashboard' : '/my-schedule'} replace />
                ) : (
                  <SignupPage />
                )
              }
            />

            <Route path="/access-denied" element={<AccessDeniedPage />} />
            <Route path="/session-expired" element={<SessionExpiredPage />} />
            
            <Route 
              path="/dashboard" 
              element={
                <ProtectedRoute requiredRole="FACILITY_MANAGER">
                  <AppShell>
                    <ManagerDashboardPage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />
            
            <Route 
              path="/staff" 
              element={
                <ProtectedRoute requiredRole="FACILITY_MANAGER">
                  <AppShell>
                    <StaffManagementPage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />

            <Route 
              path="/shifts" 
              element={
                <ProtectedRoute requiredRole="FACILITY_MANAGER">
                  <AppShell>
                    <ShiftManagementPage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />

            <Route path="/shift-management" element={<Navigate to="/shifts" replace />} />

            <Route 
              path="/roster/weekly" 
              element={
                <ProtectedRoute requiredRole="FACILITY_MANAGER">
                  <AppShell>
                    <WorkspaceErrorBoundary workspaceName="Roster Workspace">
                      <WeeklyRosterPage />
                    </WorkspaceErrorBoundary>
                  </AppShell>
                </ProtectedRoute>
              } 
            />
            
            <Route path="/weekly-roster" element={<Navigate to="/roster/weekly" replace />} />

            <Route 
              path="/manager/shift-requests" 
              element={
                <ProtectedRoute requiredRole="FACILITY_MANAGER">
                  <AppShell>
                    <ManagerRequestReviewPage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />
            
            <Route path="/shift-requests-review" element={<Navigate to="/manager/shift-requests" replace />} />

            <Route 
              path="/manager/audit-history" 
              element={
                <ProtectedRoute requiredRole="FACILITY_MANAGER">
                  <AppShell>
                    <AuditHistoryPage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />
            
            <Route 
              path="/reference-data" 
              element={
                <ProtectedRoute requiredRole="FACILITY_MANAGER">
                  <AppShell>
                    <ReferenceDataPage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />

            <Route 
              path="/reference-data/labor-law-rules" 
              element={
                <ProtectedRoute requiredRole="FACILITY_MANAGER">
                  <AppShell>
                    <LaborLawRulesPage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />
            
            <Route 
              path="/export" 
              element={
                <ProtectedRoute requiredRole="FACILITY_MANAGER">
                  <AppShell>
                    <ExportPage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />
            
            <Route
              path="/my-schedule" 
              element={
                <ProtectedRoute requiredRole="GROUND_STAFF">
                  <AppShell>
                    <MySchedulePage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />

            <Route 
              path="/shift-requests" 
              element={
                <ProtectedRoute requiredRole="GROUND_STAFF">
                  <AppShell>
                    <ShiftRequestPage />
                  </AppShell>
                </ProtectedRoute>
              } 
            />

            <Route 
              path="/request-history" 
              element={
                <ProtectedRoute requiredRole="GROUND_STAFF">
                  <AppShell>
                    <ShiftRequestHistory />
                  </AppShell>
                </ProtectedRoute>
              } 
            />
            
            <Route 
              path="/" 
              element={
                isAuthenticated ? (
                  <Navigate to={user?.role === 'FACILITY_MANAGER' ? '/dashboard' : '/my-schedule'} replace />
                ) : (
                  <Navigate to="/login" replace />
                )
              } 
            />
            
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </AuthGuard>
      </BrowserRouter>
    </ErrorBoundary>
  )
}

const styles = {
  placeholder: {
    backgroundColor: 'white',
    padding: '2rem',
    borderRadius: '8px',
    boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
    textAlign: 'center' as const
  }
}

export default App