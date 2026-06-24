import { useEffect, useState } from 'react';
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Stack,
  Tab,
  Tabs,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  Typography
} from '@mui/material';
import { approveProviderKyc, listCatalogPlaces, listCatalogRegions, listPendingProviders } from '../api/admin';

export default function AdminPanel() {
  const [tab, setTab] = useState(0);
  const [pendingProviders, setPendingProviders] = useState<any[]>([]);
  const [catalogRegions, setCatalogRegions] = useState<any[]>([]);
  const [catalogPlaces, setCatalogPlaces] = useState<any[]>([]);
  const [catalogLoading, setCatalogLoading] = useState(false);
  const [message, setMessage] = useState('');

  async function load() {
    try {
      const providersRes = await listPendingProviders();
      setPendingProviders(providersRes.data || []);
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function loadCatalog() {
    setCatalogLoading(true);
    try {
      const [regionsRes, placesRes] = await Promise.all([listCatalogRegions(), listCatalogPlaces()]);
      setCatalogRegions(regionsRes.regions || []);
      setCatalogPlaces(placesRes.places || []);
    } catch (e) {
      setMessage(String(e));
    } finally {
      setCatalogLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  useEffect(() => {
    if (tab === 1) {
      loadCatalog();
    }
  }, [tab]);

  async function approve(providerId: string) {
    try {
      await approveProviderKyc(providerId);
      setMessage(`Approved ${providerId}`);
      load();
    } catch (e) {
      setMessage(String(e));
    }
  }

  return (
    <Stack spacing={4} data-testid="admin-panel">
      <Typography variant="h4" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
        Admin
      </Typography>
      {message && (
        <Alert severity="info" data-testid="admin-message">
          {message}
        </Alert>
      )}

      <Tabs value={tab} onChange={(_, v) => setTab(v)}>
        <Tab label="KYC queue" data-testid="admin-tab-kyc" />
        <Tab label="Place catalog" data-testid="admin-tab-catalog" />
      </Tabs>

      {tab === 0 && (
        <>
          <Card sx={{ maxWidth: 560 }} data-testid="free-platform-notice">
            <CardContent>
              <Typography variant="h6" sx={{ mb: 1, fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
                Free platform
              </Typography>
              <Typography variant="body2" color="text.secondary">
                Yaatraa charges no platform commission. Travellers pay providers directly at the prices shown in
                itineraries.
              </Typography>
            </CardContent>
          </Card>

          <Box>
            <Typography variant="h6" sx={{ mb: 2, fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
              KYC queue
            </Typography>
            <Table size="small" data-testid="kyc-queue">
              <TableHead>
                <TableRow>
                  <TableCell>Provider</TableCell>
                  <TableCell>Category</TableCell>
                  <TableCell>Region</TableCell>
                  <TableCell>Status</TableCell>
                  <TableCell />
                </TableRow>
              </TableHead>
              <TableBody>
                {pendingProviders.map((p: any) => (
                  <TableRow key={p.id} data-testid={`kyc-row-${p.id}`}>
                    <TableCell>{p.attributes?.businessName || p.id}</TableCell>
                    <TableCell>{p.attributes?.category}</TableCell>
                    <TableCell>{p.attributes?.region}</TableCell>
                    <TableCell>{p.attributes?.kycStatus}</TableCell>
                    <TableCell>
                      <Button size="small" onClick={() => approve(p.id)} data-testid={`approve-kyc-${p.id}`}>
                        Approve
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
            {pendingProviders.length === 0 && (
              <Alert severity="info" data-testid="kyc-empty" sx={{ mt: 2 }}>
                No pending KYC providers.
              </Alert>
            )}
          </Box>

          <Box>
            <Typography variant="h6" sx={{ mb: 1, fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
              Disputes
            </Typography>
            <Typography variant="body2" color="text.secondary" data-testid="disputes-stub">
              Dispute resolution queue (read-only stub for PM MVP).
            </Typography>
          </Box>
        </>
      )}

      {tab === 1 && (
        <Stack spacing={3} data-testid="admin-catalog">
          {catalogLoading && (
            <Typography variant="body2" color="text.secondary" data-testid="catalog-loading">
              Loading catalog…
            </Typography>
          )}
          <Typography variant="body2" color="text.secondary">
            Read-only catalog view. Use API <code>/api/admin/catalog/*</code> for CRUD and CSV import.
          </Typography>
          <Box>
            <Typography variant="h6" gutterBottom>
              Regions ({catalogRegions.length})
            </Typography>
            <Table size="small" data-testid="catalog-regions-table">
              <TableHead>
                <TableRow>
                  <TableCell>Name</TableCell>
                  <TableCell>State</TableCell>
                  <TableCell>Status</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {catalogRegions.map((r: any) => (
                  <TableRow key={r.id}>
                    <TableCell>{r.name}</TableCell>
                    <TableCell>{r.state}</TableCell>
                    <TableCell>{r.status || 'LIVE'}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </Box>
          <Box>
            <Typography variant="h6" gutterBottom>
              Places ({catalogPlaces.length})
            </Typography>
            <Table size="small" data-testid="catalog-places-table">
              <TableHead>
                <TableRow>
                  <TableCell>Name</TableCell>
                  <TableCell>Region</TableCell>
                  <TableCell>Category</TableCell>
                </TableRow>
              </TableHead>
              <TableBody>
                {catalogPlaces.slice(0, 20).map((p: any) => (
                  <TableRow key={p.id}>
                    <TableCell>{p.name}</TableCell>
                    <TableCell>{p.region}</TableCell>
                    <TableCell>{p.category}</TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </Box>
        </Stack>
      )}
    </Stack>
  );
}
