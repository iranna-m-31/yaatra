import {
  Box,
  Chip,
  Stack,
  Step,
  StepLabel,
  Stepper,
  Typography
} from '@mui/material';
import CheckCircleIcon from '@mui/icons-material/CheckCircle';
import CancelIcon from '@mui/icons-material/Cancel';
import HourglassEmptyIcon from '@mui/icons-material/HourglassEmpty';
import { bookingStatusColor } from '../theme/theme';

type Request = {
  id: string;
  category: string;
  status: string;
};

type Props = {
  requests: Request[];
  bookingStatus?: string;
};

function statusStepIcon(status: string) {
  if (status === 'ACCEPTED' || status === 'CONFIRMED_PARTIAL') {
    return <CheckCircleIcon color="success" fontSize="small" />;
  }
  if (status === 'DECLINED') {
    return <CancelIcon color="error" fontSize="small" />;
  }
  if (status === 'PENDING') {
    return <HourglassEmptyIcon color="warning" fontSize="small" />;
  }
  return <HourglassEmptyIcon color="disabled" fontSize="small" />;
}

function statusColor(status: string): 'success' | 'error' | 'warning' | 'default' {
  if (status === 'ACCEPTED' || status === 'CONFIRMED_PARTIAL') return 'success';
  if (status === 'DECLINED') return 'error';
  if (status === 'PENDING') return 'warning';
  return 'default';
}

export default function LiveBookingTracker({ requests, bookingStatus }: Props) {
  const accepted = requests.filter((r) => r.status === 'ACCEPTED').length;
  const total = requests.length;
  const activeStep = requests.findIndex((r) => r.status === 'PENDING');
  const stepIndex = activeStep >= 0 ? activeStep : total;

  return (
    <Box data-testid="booking-tracker" sx={{ p: 2.5, borderRadius: 2, bgcolor: 'background.paper', boxShadow: 1 }}>
      <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 2 }}>
        <Typography variant="subtitle1">Providers</Typography>
        {bookingStatus && (
          <Chip
            size="small"
            label={bookingStatus.replace(/_/g, ' ')}
            color={bookingStatusColor[bookingStatus] || 'default'}
          />
        )}
      </Stack>

      {total > 0 && (
        <Stepper activeStep={stepIndex} alternativeLabel sx={{ mb: 2 }} data-testid="booking-stepper">
          {requests.map((req) => (
            <Step key={req.id} completed={req.status === 'ACCEPTED' || req.status === 'CONFIRMED_PARTIAL'}>
              <StepLabel
                error={req.status === 'DECLINED'}
                icon={statusStepIcon(req.status)}
              >
                {req.category}
              </StepLabel>
            </Step>
          ))}
        </Stepper>
      )}

      <Stack spacing={1.5}>
        {requests.map((req) => (
          <Stack key={req.id} direction="row" alignItems="center" spacing={1.5}>
            {statusStepIcon(req.status)}
            <Typography variant="body2" sx={{ flex: 1 }}>
              {req.category} provider
            </Typography>
            <Chip size="small" label={req.status} color={statusColor(req.status)} />
          </Stack>
        ))}
      </Stack>
      {total > 0 && (
        <Typography variant="caption" color="text.secondary" sx={{ mt: 2, display: 'block' }}>
          {accepted} of {total} confirmed
        </Typography>
      )}
    </Box>
  );
}
