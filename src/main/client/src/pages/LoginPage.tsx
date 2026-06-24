import { useState } from 'react';
import { Alert, Box, Button, Card, CardContent, Link as MuiLink, Stack, TextField, Typography } from '@mui/material';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { login, UserRole } from '../api/auth';

const ROLE_HOME: Record<UserRole, string> = {
  TRAVELLER: '/traveller',
  PROVIDER: '/provider',
  ADMIN: '/admin'
};

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const portal = searchParams.get('portal');
  const isProviderPortal = portal === 'provider';

  async function handleLogin() {
    try {
      setError('');
      const data = await login(email, password);
      const role = (data.user?.role as UserRole) || 'TRAVELLER';
      navigate(ROLE_HOME[role] || '/traveller');
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    }
  }

  return (
    <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
      <Card sx={{ width: '100%', maxWidth: 440 }} data-testid="login-page">
        <CardContent sx={{ p: 4 }}>
          <Stack spacing={2.5}>
            <Typography variant="h5" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
              {isProviderPortal ? 'Provider sign in' : 'Sign in to Yaatraa'}
            </Typography>
            {isProviderPortal && (
              <Typography variant="body2" color="text.secondary">
                Access your inbox and manage booking requests.
              </Typography>
            )}
            {error && (
              <Alert severity="error" data-testid="login-error">
                {error}
              </Alert>
            )}
            <TextField
              label="Email"
              type="email"
              fullWidth
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              inputProps={{ 'data-testid': 'login-email' }}
            />
            <TextField
              label="Password"
              type="password"
              fullWidth
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              inputProps={{ 'data-testid': 'login-password' }}
            />
            <Button variant="contained" size="large" onClick={handleLogin} data-testid="login-submit">
              Sign in
            </Button>
            <Typography variant="body2" textAlign="center">
              New here?{' '}
              <MuiLink
                component={Link}
                to={isProviderPortal ? '/register/provider' : '/register/traveller'}
                data-testid="go-register"
              >
                Create an account
              </MuiLink>
            </Typography>
            {!isProviderPortal && (
              <Typography variant="body2" textAlign="center">
                Provider?{' '}
                <MuiLink component={Link} to="/login?portal=provider" data-testid="go-provider-login">
                  Sign in as provider
                </MuiLink>
              </Typography>
            )}
          </Stack>
        </CardContent>
      </Card>
    </Box>
  );
}
