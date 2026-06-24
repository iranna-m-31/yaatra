import { useState, useEffect } from 'react';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  FormControl,
  InputLabel,
  Link as MuiLink,
  MenuItem,
  Select,
  Stack,
  TextField,
  Typography
} from '@mui/material';
import { Link, useNavigate } from 'react-router-dom';
import { register, UserRole } from '../api/auth';
import { fetchRegions } from '../api/regions';

export type RegisterMode = 'traveller' | 'provider';

const ROLE_HOME: Record<UserRole, string> = {
  TRAVELLER: '/traveller',
  PROVIDER: '/provider',
  ADMIN: '/admin'
};

type Props = {
  mode: RegisterMode;
};

export default function RegisterPage({ mode }: Props) {
  const isProvider = mode === 'provider';
  const accountType = isProvider ? 'PROVIDER' : 'TRAVELLER';

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [businessName, setBusinessName] = useState('');
  const [region, setRegion] = useState('Coorg');
  const [regionOptions, setRegionOptions] = useState<string[]>(['Coorg', 'Ooty', 'Hampi']);
  const [category, setCategory] = useState<'STAY' | 'TRANSPORT'>('STAY');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    fetchRegions()
      .then((data) => {
        const names = (data.regions || []).map((r) => r.name);
        if (names.length) setRegionOptions(names);
      })
      .catch(() => undefined);
  }, []);

  async function handleRegister() {
    try {
      setError('');
      const data = await register({
        email,
        password,
        displayName: displayName || undefined,
        role: accountType,
        businessName: isProvider ? businessName : undefined,
        region: isProvider ? region : undefined,
        category: isProvider ? category : undefined
      });
      const role = (data.user?.role as UserRole) || accountType;
      if (isProvider) {
        navigate('/provider/onboarding');
      } else {
        navigate(ROLE_HOME[role] || '/traveller');
      }
    } catch (e) {
      setError(e instanceof Error ? e.message : String(e));
    }
  }

  const loginPath = isProvider ? '/login?portal=provider' : '/login';

  return (
    <Box sx={{ display: 'flex', justifyContent: 'center', py: 4 }}>
      <Card sx={{ width: '100%', maxWidth: 440 }} data-testid="register-page">
        <CardContent sx={{ p: 4 }}>
          <Stack spacing={2.5}>
            <Typography variant="h5" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
              {isProvider ? 'Register your business' : 'Create your traveller account'}
            </Typography>
            {!isProvider && (
              <Typography variant="body2" color="text.secondary">
                Plan trips, get AI itineraries, and book with local providers — free.
              </Typography>
            )}
            {isProvider && (
              <Typography variant="body2" color="text.secondary">
                List stays or transport services. Your account will be reviewed before going live.
              </Typography>
            )}
            {error && (
              <Alert severity="error" data-testid="register-error">
                {error}
              </Alert>
            )}
            <TextField
              label="Email"
              type="email"
              fullWidth
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              inputProps={{ 'data-testid': 'register-email' }}
            />
            <TextField
              label="Password"
              type="password"
              fullWidth
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              inputProps={{ 'data-testid': 'register-password' }}
            />
            {!isProvider && (
              <TextField
                label="Display name (optional)"
                fullWidth
                value={displayName}
                onChange={(e) => setDisplayName(e.target.value)}
                inputProps={{ 'data-testid': 'register-display-name' }}
              />
            )}
            {isProvider && (
              <>
                <TextField
                  label="Business name"
                  fullWidth
                  value={businessName}
                  onChange={(e) => setBusinessName(e.target.value)}
                  inputProps={{ 'data-testid': 'register-business-name' }}
                />
                <FormControl fullWidth>
                  <InputLabel>Region</InputLabel>
                  <Select
                    value={region}
                    label="Region"
                    onChange={(e) => setRegion(e.target.value)}
                    data-testid="register-region"
                  >
                    {regionOptions.map((r) => (
                      <MenuItem key={r} value={r}>
                        {r}
                      </MenuItem>
                    ))}
                  </Select>
                </FormControl>
                <FormControl fullWidth>
                  <InputLabel>Category</InputLabel>
                  <Select
                    value={category}
                    label="Category"
                    onChange={(e) => setCategory(e.target.value as 'STAY' | 'TRANSPORT')}
                    data-testid="register-category"
                  >
                    <MenuItem value="STAY">Stay provider (hotels, homestays, camps)</MenuItem>
                    <MenuItem value="TRANSPORT">Vehicle / transport arranger</MenuItem>
                  </Select>
                </FormControl>
              </>
            )}
            <Button variant="contained" size="large" onClick={handleRegister} data-testid="register-submit">
              Create account
            </Button>
            <Typography variant="body2" textAlign="center">
              Already have an account?{' '}
              <MuiLink component={Link} to={loginPath} data-testid="go-login">
                Sign in
              </MuiLink>
            </Typography>
            {!isProvider && (
              <Typography variant="body2" textAlign="center">
                Are you a provider?{' '}
                <MuiLink component={Link} to="/register/provider" data-testid="go-provider-register">
                  Register your business
                </MuiLink>
              </Typography>
            )}
            {isProvider && (
              <Typography variant="body2" textAlign="center">
                Planning a trip?{' '}
                <MuiLink component={Link} to="/register/traveller" data-testid="go-traveller-register">
                  Create traveller account
                </MuiLink>
              </Typography>
            )}
          </Stack>
        </CardContent>
      </Card>
    </Box>
  );
}
