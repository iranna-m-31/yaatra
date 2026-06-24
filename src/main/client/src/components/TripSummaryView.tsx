import { useEffect, useState } from 'react';
import {
  Box,
  Button,
  Dialog,
  DialogContent,
  DialogTitle,
  Slider,
  Stack,
  Typography
} from '@mui/material';

type Leg = {
  from: string;
  to: string;
  driveMinutes: number;
  distanceKm: number;
  haltMinutes: number;
  sceneryMinutes: number;
};

type Props = {
  planId: string | null;
  open: boolean;
  onClose: () => void;
  onCostChange?: (cost: number) => void;
};

export default function TripSummaryView({ planId, open, onClose, onCostChange }: Props) {
  const [legs, setLegs] = useState<Leg[]>([]);
  const [cost, setCost] = useState(0);
  const [region, setRegion] = useState('');

  useEffect(() => {
    if (!planId || !open) return;
    fetch(`/api/itineraries/${planId}/detail`, {
      headers: { Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}` }
    })
      .then((r) => r.json())
      .then((data) => {
        const schedule = JSON.parse(data.dayScheduleJson || '{}');
        setLegs(schedule.legs || []);
        setRegion(schedule.region || '');
        setCost(Number(data.totalCostPerPerson || 0));
      })
      .catch(() => undefined);
  }, [planId, open]);

  async function saveLeg(index: number, haltMinutes: number, sceneryMinutes: number) {
    if (!planId) return;
    const res = await fetch(`/api/itineraries/${planId}/customize`, {
      method: 'PATCH',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}`
      },
      body: JSON.stringify({ legs: [{ index, haltMinutes, sceneryMinutes }] })
    });
    if (res.ok) {
      const data = await res.json();
      const newCost = Number(data.totalCostPerPerson);
      setCost(newCost);
      onCostChange?.(newCost);
    }
  }

  return (
    <Dialog open={open} onClose={onClose} maxWidth="md" fullWidth data-testid="trip-summary-view">
      <DialogTitle sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
        Trip summary {region ? `· ${region}` : ''}
      </DialogTitle>
      <DialogContent>
        <Stack spacing={3}>
          {legs.map((leg, index) => (
            <Box key={index} sx={{ p: 2, border: 1, borderColor: 'divider', borderRadius: 2 }}>
              <Typography variant="subtitle1" sx={{ mb: 1 }}>
                {leg.from} → {leg.to}
              </Typography>
              <Typography variant="body2" color="text.secondary" sx={{ mb: 1.5 }}>
                Drive ~{leg.driveMinutes} min · {leg.distanceKm} km
              </Typography>
              <Typography variant="caption">Halt at destination (min 15)</Typography>
              <Slider
                value={leg.haltMinutes}
                min={15}
                max={180}
                step={5}
                valueLabelDisplay="auto"
                onChange={(_, v) => {
                  const halt = v as number;
                  const next = [...legs];
                  next[index] = { ...leg, haltMinutes: halt };
                  setLegs(next);
                }}
                onChangeCommitted={(_, v) => saveLeg(index, v as number, leg.sceneryMinutes)}
                data-testid={`halt-slider-${index}`}
              />
              <Typography variant="caption">Scenery / photo time (min 10)</Typography>
              <Slider
                value={leg.sceneryMinutes}
                min={10}
                max={120}
                step={5}
                valueLabelDisplay="auto"
                onChange={(_, v) => {
                  const scenery = v as number;
                  const next = [...legs];
                  next[index] = { ...leg, sceneryMinutes: scenery };
                  setLegs(next);
                }}
                onChangeCommitted={(_, v) => saveLeg(index, leg.haltMinutes, v as number)}
                data-testid={`scenery-slider-${index}`}
              />
            </Box>
          ))}
          {legs.length === 0 && (
            <Typography variant="body2" color="text.secondary">
              Generate plans to see leg-by-leg summary.
            </Typography>
          )}
          <Typography variant="h6">₹{cost.toLocaleString('en-IN')} / person</Typography>
          <Button variant="contained" onClick={onClose}>
            Done
          </Button>
        </Stack>
      </DialogContent>
    </Dialog>
  );
}
