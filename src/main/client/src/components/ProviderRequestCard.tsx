import { Box, Button, Card, CardContent, Chip, Stack, Typography } from '@mui/material';

type Props = {
  id: string;
  category: string;
  status: string;
  offeredPrice?: number;
  onAccept: () => void;
  onDecline: () => void;
  onCounter: () => void;
};

export default function ProviderRequestCard({
  id,
  category,
  status,
  offeredPrice,
  onAccept,
  onDecline,
  onCounter
}: Props) {
  const pending = status === 'PENDING';

  return (
    <Card
      data-testid={`provider-request-${id}`}
      sx={{
        maxWidth: 800,
        mx: 'auto',
        width: '100%',
        border: '1px solid',
        borderColor: 'divider'
      }}
    >
      <CardContent sx={{ p: 3 }}>
        <Stack direction="row" justifyContent="space-between" alignItems="flex-start" sx={{ mb: 1.5 }}>
          <Chip label={category} size="small" color="primary" variant="outlined" />
          {pending && (
            <Chip label="Respond soon" size="small" color="warning" variant="outlined" />
          )}
        </Stack>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 0.5 }}>
          Status: {status}
        </Typography>
        <Typography variant="h6" sx={{ mb: 2 }}>
          Offered: ₹{offeredPrice?.toLocaleString('en-IN') ?? '—'}
        </Typography>
        {pending && (
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={1.5}>
            <Button
              variant="contained"
              onClick={onAccept}
              data-testid={`accept-${id}`}
              sx={{ minWidth: 120 }}
            >
              Accept
            </Button>
            <Button variant="outlined" color="error" onClick={onDecline} data-testid={`decline-${id}`}>
              Decline
            </Button>
            <Button variant="text" onClick={onCounter} data-testid={`counter-${id}`}>
              Counter
            </Button>
          </Stack>
        )}
      </CardContent>
    </Card>
  );
}
