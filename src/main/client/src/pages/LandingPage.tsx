import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { Box, Button, Card, CardContent, Chip, Stack, Typography } from '@mui/material';
import MapOutlinedIcon from '@mui/icons-material/MapOutlined';
import BecomeProviderDialog from '../components/BecomeProviderDialog';
import { fetchRegions, RegionConfig } from '../api/regions';
import { heroGradient, regionHeroImages } from '../theme/theme';

export default function LandingPage() {
  const [providerDialogOpen, setProviderDialogOpen] = useState(false);
  const [liveRegions, setLiveRegions] = useState<RegionConfig[]>([]);

  const loadLiveRegions = () => {
    fetchRegions(undefined, 'LIVE')
      .then((data) => setLiveRegions(data.regions || []))
      .catch(() => undefined);
  };

  useEffect(() => {
    loadLiveRegions();
    const onFocus = () => loadLiveRegions();
    window.addEventListener('focus', onFocus);
    return () => window.removeEventListener('focus', onFocus);
  }, []);

  const regionNames = liveRegions.map((r) => r.name);

  const displayRegions = useMemo(() => {
    const priority = ['Coorg', 'Ooty', 'Hampi', 'Mysuru', 'Gokarna', 'Munnar'];
    return [...liveRegions]
      .sort((a, b) => {
        const ai = priority.indexOf(a.name);
        const bi = priority.indexOf(b.name);
        if (ai >= 0 && bi >= 0) return ai - bi;
        if (ai >= 0) return -1;
        if (bi >= 0) return 1;
        return a.name.localeCompare(b.name);
      })
      .slice(0, 10);
  }, [liveRegions]);

  return (
    <Box data-testid="landing-hero" sx={{ mx: -3, mt: -3 }}>
      <Box
        sx={{
          background: heroGradient,
          color: '#fff',
          px: { xs: 3, md: 6 },
          py: { xs: 6, md: 10 },
          borderRadius: { md: '0 0 24px 24px' }
        }}
      >
        <Stack spacing={3} maxWidth={720}>
          <Stack direction="row" alignItems="center" spacing={1}>
            <MapOutlinedIcon sx={{ fontSize: 32 }} />
            <Typography variant="overline" sx={{ letterSpacing: 2, opacity: 0.9 }}>
              Now live in {regionNames.length || 10} destinations
            </Typography>
          </Stack>
          <Typography
            variant="h3"
            sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif', fontWeight: 700, lineHeight: 1.2 }}
          >
            Plan your India trip on a map
          </Typography>
          <Typography variant="h6" sx={{ fontWeight: 400, opacity: 0.92, lineHeight: 1.6 }}>
            Draw your route, get AI itineraries, and book directly with local hotels and cab operators — all in
            one flow.
          </Typography>
          <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap>
            {(regionNames.length ? regionNames : ['Coorg', 'Ooty', 'Hampi']).slice(0, 6).map((r) => (
              <Chip key={r} label={r} size="small" sx={{ bgcolor: 'rgba(255,255,255,0.2)', color: '#fff' }} />
            ))}
            {regionNames.length > 6 && (
              <Chip label={`+${regionNames.length - 6} more`} size="small" sx={{ bgcolor: 'rgba(255,255,255,0.15)', color: '#fff' }} />
            )}
          </Stack>
          <Typography variant="body2" sx={{ opacity: 0.8 }} data-testid="landing-free-platform">
            No platform fees — plan and book for free · verified local providers · 2 hr avg response time
          </Typography>
          <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2}>
            <Button
              component={Link}
              to="/register/traveller"
              variant="contained"
              size="large"
              data-testid="landing-cta"
              sx={{ px: 4, bgcolor: '#1B4965', '&:hover': { bgcolor: '#153a52' } }}
            >
              Start planning
            </Button>
            <Button
              component={Link}
              to="/login"
              variant="outlined"
              size="large"
              sx={{ borderColor: 'rgba(255,255,255,0.6)', color: '#fff', '&:hover': { borderColor: '#fff' } }}
            >
              Sign in
            </Button>
            <Button
              variant="text"
              size="large"
              onClick={() => setProviderDialogOpen(true)}
              data-testid="landing-become-provider"
              sx={{ color: 'rgba(255,255,255,0.9)', '&:hover': { bgcolor: 'rgba(255,255,255,0.08)' } }}
            >
              Become a provider
            </Button>
          </Stack>
        </Stack>
      </Box>
      <BecomeProviderDialog open={providerDialogOpen} onClose={() => setProviderDialogOpen(false)} />
      <Stack direction={{ xs: 'column', md: 'row' }} spacing={3} sx={{ p: { xs: 3, md: 6 } }} flexWrap="wrap" useFlexGap data-testid="landing-region-cards">
        {(displayRegions.length ? displayRegions : [{ name: 'Coorg' }, { name: 'Ooty' }, { name: 'Hampi' }] as RegionConfig[]).map((region) => (
          <Card
            key={region.name}
            sx={{
              flex: { md: '1 1 280px' },
              maxWidth: { md: 360 },
              overflow: 'hidden'
            }}
            data-testid={`region-card-${region.name.toLowerCase()}`}
          >
            <Box
              sx={{
                height: 120,
                background: regionHeroImages[region.name] || heroGradient
              }}
            />
            <CardContent>
              <Typography variant="h6" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif', mb: 0.5 }}>
                {region.name}
              </Typography>
              <Typography variant="body2" color="text.secondary">
                {region.state ? `${region.state} · ` : ''}Explore temples, viewpoints, and hidden gems — build your route stop by stop.
              </Typography>
            </CardContent>
          </Card>
        ))}
      </Stack>
    </Box>
  );
}
