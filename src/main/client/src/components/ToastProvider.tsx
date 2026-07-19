import { createContext, useContext, useState, ReactNode, useCallback } from 'react';
import { Snackbar, Alert, IconButton, Stack } from '@mui/material';
import CloseIcon from '@mui/icons-material/Close';

export type ToastSeverity = 'success' | 'error' | 'warning' | 'info';

export interface Toast {
  id: string;
  message: string;
  severity: ToastSeverity;
  duration?: number;
}

interface ToastContextValue {
  toasts: Toast[];
  showToast: (message: string, severity: ToastSeverity, duration?: number) => void;
  hideToast: (id: string) => void;
}

const ToastContext = createContext<ToastContextValue | null>(null);

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);

  const showToast = useCallback((message: string, severity: ToastSeverity, duration = 5000) => {
    const id = Math.random().toString(36).substring(2, 9);
    setToasts((prev) => [...prev, { id, message, severity, duration }]);
  }, []);

  const hideToast = useCallback((id: string) => {
    setToasts((prev) => prev.filter((t) => t.id !== id));
  }, []);

  return (
    <ToastContext.Provider value={{ toasts, showToast, hideToast }}>
      {children}
      <Stack direction="column" spacing={1} sx={{ position: 'fixed', bottom: 24, right: 24, zIndex: 1400, pointerEvents: 'none' }}>
        {toasts.map((toast) => (
          <Snackbar
            key={toast.id}
            open={true}
            autoHideDuration={toast.duration}
            onClose={() => hideToast(toast.id)}
            sx={{ pointerEvents: 'auto', minWidth: 300, maxWidth: 400 }}
          >
            <Alert
              severity={toast.severity}
              variant="filled"
              action={
                <IconButton size="small" color="inherit" onClick={() => hideToast(toast.id)}>
                  <CloseIcon fontSize="small" />
                </IconButton>
              }
            >
              {toast.message}
            </Alert>
          </Snackbar>
        ))}
      </Stack>
    </ToastContext.Provider>
  );
}

export function useToast() {
  const context = useContext(ToastContext);
  if (!context) {
    throw new Error('useToast must be used within a ToastProvider');
  }
  return context;
}

export default ToastProvider;