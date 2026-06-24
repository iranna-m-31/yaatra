import { Link, useNavigate } from 'react-router-dom';
import { AppBar, Box, Button, Container, Toolbar, Typography } from '@mui/material';
import { currentRole, logout } from '../api/auth';

type Props = {
  children: React.ReactNode;
};

export default function AppShell({ children }: Props) {
  const token = localStorage.getItem('yaatraa_token');
  const role = currentRole();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login');
  }

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: 'background.default' }}>
      <AppBar position="static" elevation={1}>
        <Toolbar sx={{ minHeight: 64 }}>
          <Typography
            variant="h6"
            component={Link}
            to="/"
            sx={{
              flexGrow: 1,
              textDecoration: 'none',
              color: 'inherit',
              fontFamily: '"Plus Jakarta Sans", sans-serif',
              fontWeight: 700
            }}
            data-testid="app-title"
          >
            Yaatraa
          </Typography>
          {token && role === 'TRAVELLER' && (
            <Button color="inherit" component={Link} to="/traveller" data-testid="nav-traveller">
              Traveller
            </Button>
          )}
          {token && role === 'PROVIDER' && (
            <Button color="inherit" component={Link} to="/provider" data-testid="nav-provider">
              Provider
            </Button>
          )}
          {token && role === 'ADMIN' && (
            <Button color="inherit" component={Link} to="/admin" data-testid="nav-admin">
              Admin
            </Button>
          )}
          {token ? (
            <Button color="inherit" onClick={handleLogout} data-testid="logout-button">
              Logout
            </Button>
          ) : (
            <>
              <Button color="inherit" component={Link} to="/login" data-testid="nav-login">
                Sign in
              </Button>
              <Button color="inherit" component={Link} to="/register/traveller" data-testid="nav-register">
                Start planning
              </Button>
              <Button color="inherit" component={Link} to="/register/provider" data-testid="nav-for-providers">
                For providers
              </Button>
            </>
          )}
        </Toolbar>
      </AppBar>
      <Container maxWidth="lg" sx={{ py: 3 }}>
        {children}
      </Container>
    </Box>
  );
}
