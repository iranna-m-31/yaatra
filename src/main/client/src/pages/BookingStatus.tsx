import { useCallback, useEffect, useMemo, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import {
  Alert,
  Button,
  Chip,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Link,
  Rating,
  Stack,
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableRow,
  TextField,
  Typography
} from '@mui/material';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import LiveBookingTracker from '../components/LiveBookingTracker';
import {
  cancelBooking,
  confirmBookingFull,
  getBooking,
  listBookingRequests,
  partialConfirmBooking,
  rateProvider,
  travellerRejectRequest
} from '../api/bookings';

type RequestRow = {
  id: string;
  attributes: { category: string; status: string; offeredPrice?: number; providerId?: string };
};

export default function BookingStatus() {
  const { bookingId } = useParams();
  const navigate = useNavigate();
  const [booking, setBooking] = useState<any>(null);
  const [requests, setRequests] = useState<RequestRow[]>([]);
  const [ticketAlerts, setTicketAlerts] = useState<any[]>([]);
  const [message, setMessage] = useState('');
  const [loading, setLoading] = useState(false);
  const [ratingOpen, setRatingOpen] = useState(false);
  const [ratingScore, setRatingScore] = useState(5);
  const [ratingComment, setRatingComment] = useState('');
  const [ratingProviderId, setRatingProviderId] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!bookingId) return;
    setLoading(true);
    try {
      const [bookingRes, reqRes] = await Promise.all([
        getBooking(bookingId),
        listBookingRequests(bookingId)
      ]);
      setBooking(bookingRes.data);
      setRequests(reqRes.data || []);
      const tripId = bookingRes.data?.attributes?.tripId;
      if (tripId) {
        fetch(`/api/trips/${tripId}?portal_id=yaatraa`, {
          headers: { Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}` }
        })
          .then((r) => r.json())
          .then((trip) => {
            const region = trip.data?.attributes?.destinationRegion;
            if (region) {
              fetch(`/api/places/ticket-alerts?region=${encodeURIComponent(region)}`)
                .then((tr) => tr.json())
                .then((data) => setTicketAlerts(data.alerts || []))
                .catch(() => undefined);
            }
          })
          .catch(() => undefined);
      }
    } catch (e) {
      setMessage(String(e));
    } finally {
      setLoading(false);
    }
  }, [bookingId]);

  useEffect(() => {
    refresh();
    const timer = setInterval(refresh, 3000);
    return () => clearInterval(timer);
  }, [refresh]);

  const accepted = useMemo(
    () => requests.filter((r) => r.attributes.status === 'ACCEPTED'),
    [requests]
  );
  const pending = useMemo(
    () => requests.filter((r) => r.attributes.status === 'PENDING'),
    [requests]
  );
  const declined = useMemo(
    () => requests.filter((r) => r.attributes.status === 'DECLINED'),
    [requests]
  );

  const status = booking?.attributes?.status || '';
  const canPartialConfirm =
    accepted.length > 0 &&
    pending.length === 0 &&
    declined.length > 0 &&
    !['PARTIALLY_CONFIRMED', 'CONFIRMED', 'CANCELLED'].includes(status);

  const canFullConfirm =
    accepted.length > 0 &&
    pending.length === 0 &&
    declined.length === 0 &&
    !['PARTIALLY_CONFIRMED', 'CONFIRMED', 'CANCELLED'].includes(status);

  const trackerRequests = requests.map((r) => ({
    id: r.id,
    category: r.attributes.category,
    status: r.attributes.status
  }));

  async function handlePartialConfirm() {
    if (!bookingId) return;
    try {
      await partialConfirmBooking(bookingId);
      setMessage('Booking partially confirmed.');
      refresh();
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function handleFullConfirm() {
    if (!bookingId) return;
    try {
      await confirmBookingFull(bookingId);
      setMessage('Trip locked in 🎉');
      refresh();
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function handleCancel() {
    if (!bookingId) return;
    try {
      await cancelBooking(bookingId);
      setMessage('Booking cancelled.');
      refresh();
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function handleRejectProvider(requestId: string) {
    try {
      await travellerRejectRequest(requestId);
      setMessage('Provider rejected — finding alternatives.');
      refresh();
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function submitRating(overrideProviderId?: string) {
    const pid = overrideProviderId ?? ratingProviderId;
    if (!pid || !bookingId) return;
    try {
      await rateProvider(pid, ratingScore, bookingId, ratingComment);
      setRatingProviderId(pid);
      setMessage('Thanks for your rating!');
      setRatingOpen(false);
    } catch (e) {
      setMessage(String(e));
    }
  }

  if (!bookingId) {
    return <Alert severity="warning">Missing booking id</Alert>;
  }

  return (
    <Stack spacing={3} data-testid="booking-status">
      <Button
        startIcon={<ArrowBackIcon />}
        onClick={() => navigate('/traveller')}
        data-testid="back-to-traveller"
        sx={{ alignSelf: 'flex-start' }}
      >
        Back to planner
      </Button>

      <Stack direction="row" justifyContent="space-between" alignItems="center" flexWrap="wrap" gap={2}>
        <Typography variant="h4" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
          Booking status
        </Typography>
        {booking && (
          <Alert severity="info" icon={false} data-testid="booking-status-chip" sx={{ py: 0.5 }}>
            Status: <strong>{status}</strong>
            {loading && ' (refreshing…)'}
          </Alert>
        )}
      </Stack>

      {message && (
        <Alert severity="info" data-testid="booking-message">
          {message}
        </Alert>
      )}

      {ticketAlerts.map((alert: any) => (
        <Alert
          key={alert.id}
          severity={alert.ticketAvailability === 'SOLD_OUT' ? 'error' : 'warning'}
          data-testid={`ticket-alert-${alert.id}`}
        >
          {alert.name}:{' '}
          {alert.ticketAvailability === 'SOLD_OUT'
            ? 'Tickets sold out — adjust your itinerary'
            : alert.ticketRequired
              ? `Tickets required — book via ${alert.ticketAuthority || 'authority'}`
              : 'Check ticket availability'}
          {alert.ticketBookingUrl && (
            <>
              {' '}
              <Link href={alert.ticketBookingUrl} target="_blank" rel="noreferrer">
                Book tickets
              </Link>
            </>
          )}
        </Alert>
      ))}

      {status === 'DISPATCHING' && pending.length > 0 && (
        <Alert severity="info">Waiting for providers to respond…</Alert>
      )}

      {canPartialConfirm && declined.length > 0 && (
        <Alert severity="warning">
          Some providers declined. You can proceed with confirmed providers or reject accepted ones to try alternatives.
        </Alert>
      )}

      {status === 'CONFIRMED' && (
        <Alert severity="success">
          Trip locked in 🎉{' '}
          <Button size="small" onClick={() => setRatingOpen(true)} data-testid="rate-provider-prompt">
            Rate your providers
          </Button>
        </Alert>
      )}

      <LiveBookingTracker requests={trackerRequests} bookingStatus={status} />

      <Table size="small" data-testid="provider-requests-table">
        <TableHead>
          <TableRow>
            <TableCell>Category</TableCell>
            <TableCell>Status</TableCell>
            <TableCell>Offered</TableCell>
            <TableCell />
          </TableRow>
        </TableHead>
        <TableBody>
          {requests.map((req) => (
            <TableRow key={req.id} data-testid={`request-row-${req.id}`}>
              <TableCell>{req.attributes.category}</TableCell>
              <TableCell>
                <Chip size="small" label={req.attributes.status} data-testid={`request-status-${req.id}`} />
              </TableCell>
              <TableCell>₹{req.attributes.offeredPrice ?? '—'}</TableCell>
              <TableCell>
                {req.attributes.status === 'ACCEPTED' && !['CONFIRMED', 'CANCELLED'].includes(status) && (
                  <Button
                    size="small"
                    color="warning"
                    onClick={() => handleRejectProvider(req.id)}
                    data-testid={`traveller-reject-${req.id}`}
                  >
                    Reject provider
                  </Button>
                )}
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>

      <Stack direction="row" spacing={2} flexWrap="wrap" alignItems="center">
        {canPartialConfirm && (
          <Button variant="contained" onClick={handlePartialConfirm} data-testid="partial-confirm">
            Proceed with confirmed providers
          </Button>
        )}
        {canFullConfirm && (
          <Button variant="contained" color="success" onClick={handleFullConfirm} data-testid="full-confirm">
            Confirm all providers
          </Button>
        )}
        {!canPartialConfirm && !canFullConfirm && pending.length > 0 && (
          <Typography variant="body2" color="text.secondary">
            Waiting for providers…
          </Typography>
        )}
        {booking?.attributes?.itineraryPdfUrl && (
          <Link href={booking.attributes.itineraryPdfUrl} target="_blank" rel="noreferrer" data-testid="pdf-download">
            Download itinerary PDF
          </Link>
        )}
        {booking &&
          !['CANCELLED'].includes(status) &&
          ['PARTIALLY_CONFIRMED', 'CONFIRMED', 'DISPATCHING'].includes(status) && (
            <Button variant="outlined" color="error" onClick={handleCancel} data-testid="cancel-booking">
              Cancel booking
            </Button>
          )}
      </Stack>

      <Dialog open={ratingOpen} onClose={() => setRatingOpen(false)} data-testid="rating-dialog">
        <DialogTitle>Rate your provider</DialogTitle>
        <DialogContent>
          <Stack spacing={2} sx={{ pt: 1 }}>
            <Rating value={ratingScore} onChange={(_, v) => setRatingScore(v || 5)} data-testid="rating-stars" />
            <TextField
              label="Comment (optional)"
              multiline
              value={ratingComment}
              onChange={(e) => setRatingComment(e.target.value)}
              data-testid="rating-comment"
            />
            {accepted[0]?.attributes?.providerId && (
              <Typography variant="caption" color="text.secondary">
                Provider ID: {accepted[0].attributes.providerId}
              </Typography>
            )}
          </Stack>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setRatingOpen(false)}>Cancel</Button>
          <Button
            variant="contained"
            onClick={() => {
              const pid = ratingProviderId || accepted[0]?.attributes?.providerId || 'unknown';
              submitRating(pid);
            }}
            data-testid="rating-submit"
          >
            Submit
          </Button>
        </DialogActions>
      </Dialog>
    </Stack>
  );
}
