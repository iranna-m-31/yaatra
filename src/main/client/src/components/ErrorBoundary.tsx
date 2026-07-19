import { Component, ErrorInfo, ReactNode } from 'react';
import { Alert, Box, Button, Stack, Typography } from '@mui/material';
import RefreshIcon from '@mui/icons-material/Refresh';

interface Props {
  children: ReactNode;
  fallback?: ReactNode;
}

interface State {
  hasError: boolean;
  error: Error | null;
}

export class ErrorBoundary extends Component<Props, State> {
  constructor(props: Props) {
    super(props);
    this.state = { hasError: false, error: null };
  }

  static getDerivedStateFromError(error: Error): State {
    return { hasError: true, error };
  }

  componentDidCatch(error: Error, errorInfo: ErrorInfo) {
    console.error('ErrorBoundary caught an error:', error, errorInfo);
  }

  handleRetry = () => {
    this.setState({ hasError: false, error: null });
  };

  render() {
    if (this.state.hasError) {
      if (this.props.fallback) {
        return this.props.fallback;
      }
      return (
        <Box sx={{ p: 4, textAlign: 'center', minHeight: 300, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
          <Stack spacing={3} maxWidth={400} sx={{ mx: 'auto' }}>
            <Typography variant="h5" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
              Something went wrong
            </Typography>
            <Alert severity="error" variant="filled">
              {this.state.error?.message || 'An unexpected error occurred'}
            </Alert>
            <Button variant="contained" startIcon={<RefreshIcon />} onClick={this.handleRetry}>
              Try again
            </Button>
            <Typography variant="body2" color="text.secondary">
              If the problem persists, please refresh the page or contact support.
            </Typography>
          </Stack>
        </Box>
      );
    }
    return this.props.children;
  }
}

export default ErrorBoundary;