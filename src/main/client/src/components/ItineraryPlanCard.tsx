import { Box, Button, Card, CardContent, Chip, Stack, Typography } from '@mui/material';

type Props = {
  id: string;
  variantName: string;
  summary: string;
  totalCostPerPerson: number;
  days?: number;
  region?: string;
  selected: boolean;
  onSelect: () => void;
  onViewSummary?: () => void;
};

const BADGES: Record<string, string> = {
  Budget: 'Best value',
  Balanced: 'Recommended',
  Premium: 'Comfort first'
};

export default function ItineraryPlanCard({
  id,
  variantName,
  summary,
  totalCostPerPerson,
  days,
  region,
  selected,
  onSelect,
  onViewSummary
}: Props) {
  const badge = BADGES[variantName];
  const isRecommended = variantName === 'Balanced';

  return (
    <Card
      data-testid={`itinerary-card-${id}`}
      sx={{
        minWidth: 300,
        maxWidth: 340,
        border: selected ? '2px solid' : '1px solid',
        borderColor: selected ? 'primary.main' : 'divider',
        transition: 'border-color 0.2s ease, box-shadow 0.2s ease',
        '&:hover': { boxShadow: '0 8px 32px rgba(27, 73, 101, 0.12)' }
      }}
    >
      <CardContent sx={{ p: 2.5 }}>
        <Stack direction="row" justifyContent="space-between" alignItems="flex-start" sx={{ mb: 1 }}>
          {badge && (
            <Chip
              label={badge}
              size="small"
              color={isRecommended ? 'primary' : 'default'}
              variant={isRecommended ? 'filled' : 'outlined'}
            />
          )}
          {selected && <Chip label="Selected" size="small" color="success" />}
        </Stack>
        <Typography variant="h6" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif', mb: 0.5 }}>
          {variantName}
        </Typography>
        {(days || region) && (
          <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
            {days ? `${days} days` : ''}
            {days && region ? ' · ' : ''}
            {region || ''}
          </Typography>
        )}
        <Box sx={{ borderTop: 1, borderColor: 'divider', pt: 1.5, pb: 1.5 }}>
          <Typography variant="body2" color="text.secondary" sx={{ lineHeight: 1.6 }}>
            {summary}
          </Typography>
        </Box>
        <Typography
          variant="subtitle1"
          sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif', fontWeight: 600, mb: 2 }}
        >
          ₹{totalCostPerPerson?.toLocaleString('en-IN')} / person
        </Typography>
        <Button
          fullWidth
          variant={selected ? 'contained' : 'outlined'}
          onClick={onSelect}
          data-testid={`select-plan-${id}`}
          sx={{ mb: onViewSummary ? 1 : 0 }}
        >
          {selected ? 'Selected' : 'Select'}
        </Button>
        {onViewSummary && (
          <Button fullWidth size="small" onClick={onViewSummary} data-testid={`view-summary-${id}`}>
            View summary
          </Button>
        )}
      </CardContent>
    </Card>
  );
}
