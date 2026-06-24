import { ReactNode } from 'react';
import { Box, Stack } from '@mui/material';

type Props = {
  children: ReactNode;
};

export default function ItineraryComparison({ children }: Props) {
  return (
    <Box
      data-testid="itinerary-comparison"
      sx={{
        display: 'grid',
        gridTemplateColumns: { xs: '1fr', md: 'repeat(3, 1fr)' },
        gap: 2
      }}
    >
      <Stack spacing={2} direction={{ xs: 'column', md: 'row' }} sx={{ gridColumn: '1 / -1', flexWrap: 'wrap' }}>
        {children}
      </Stack>
    </Box>
  );
}
