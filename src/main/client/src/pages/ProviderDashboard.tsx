import { useEffect, useState } from 'react';
import {
  Alert,
  Button,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Stack,
  TextField,
  Typography
} from '@mui/material';
import ProviderRequestCard from '../components/ProviderRequestCard';
import { acceptRequest, counterRequest, declineRequest, listBookingRequests } from '../api/client';

export default function ProviderDashboard() {
  const [requests, setRequests] = useState<any[]>([]);
  const [filter, setFilter] = useState<'ALL' | 'PENDING' | 'ACCEPTED'>('ALL');
  const [message, setMessage] = useState('');
  const [counterId, setCounterId] = useState<string | null>(null);
  const [counterPrice, setCounterPrice] = useState('');

  async function load() {
    try {
      const res = await listBookingRequests();
      setRequests(res.data || []);
    } catch (e) {
      setMessage(String(e));
    }
  }

  useEffect(() => {
    load();
    const timer = setInterval(load, 5000);
    return () => clearInterval(timer);
  }, []);

  async function accept(id: string) {
    try {
      await acceptRequest(id);
      setMessage('Request accepted');
      load();
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function decline(id: string) {
    try {
      await declineRequest(id);
      setMessage('Request declined');
      load();
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function submitCounter() {
    if (!counterId) return;
    try {
      await counterRequest(counterId, Number(counterPrice));
      setMessage('Counter offer sent');
      setCounterId(null);
      load();
    } catch (e) {
      setMessage(String(e));
    }
  }

  return (
    <Stack spacing={3} data-testid="provider-dashboard">
      <Stack direction="row" justifyContent="space-between" alignItems="center" flexWrap="wrap" gap={2}>
        <Typography variant="h4" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
          Provider inbox
        </Typography>
        <Chip label="94% response rate" size="small" color="primary" variant="outlined" />
      </Stack>
      <Stack direction="row" spacing={1}>
        {(['ALL', 'PENDING', 'ACCEPTED'] as const).map((f) => (
          <Chip
            key={f}
            label={f === 'ALL' ? 'All' : f.charAt(0) + f.slice(1).toLowerCase()}
            onClick={() => setFilter(f)}
            color={filter === f ? 'primary' : 'default'}
            variant={filter === f ? 'filled' : 'outlined'}
            data-testid={`inbox-filter-${f.toLowerCase()}`}
          />
        ))}
      </Stack>
      {message && (
        <Alert severity="info" data-testid="provider-message">
          {message}
        </Alert>
      )}
      {requests.length === 0 && (
        <Alert severity="info" data-testid="provider-empty">
          <Typography variant="subtitle2" gutterBottom>
            No requests yet
          </Typography>
          When travellers book trips in your region, you&apos;ll see requests here. We&apos;ll notify you instantly.
          <Typography variant="body2" sx={{ mt: 1, fontStyle: 'italic' }}>
            Tip: Keep your availability calendar updated for faster matches.
          </Typography>
        </Alert>
      )}
      <Stack spacing={2}>
        {requests
          .filter((req) => filter === 'ALL' || req.attributes.status === filter)
          .map((req) => (
          <ProviderRequestCard
            key={req.id}
            id={req.id}
            category={req.attributes.category}
            status={req.attributes.status}
            offeredPrice={req.attributes.offeredPrice}
            onAccept={() => accept(req.id)}
            onDecline={() => decline(req.id)}
            onCounter={() => {
              setCounterId(req.id);
              setCounterPrice(String(req.attributes.offeredPrice || ''));
            }}
          />
        ))}
      </Stack>
      <Dialog open={!!counterId} onClose={() => setCounterId(null)} data-testid="counter-dialog">
        <DialogTitle>Counter offer</DialogTitle>
        <DialogContent>
          <TextField
            label="Offered price"
            type="number"
            fullWidth
            sx={{ mt: 1 }}
            value={counterPrice}
            onChange={(e) => setCounterPrice(e.target.value)}
            inputProps={{ 'data-testid': 'counter-price' }}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setCounterId(null)}>Cancel</Button>
          <Button variant="contained" onClick={submitCounter} data-testid="counter-submit">
            Send counter
          </Button>
        </DialogActions>
      </Dialog>
    </Stack>
  );
}
