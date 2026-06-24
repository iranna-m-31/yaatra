import { useCallback, useEffect, useMemo, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Alert,
  Box,
  Button,
  Chip,
  FormControl,
  InputLabel,
  MenuItem,
  Select,
  Stack,
  Tab,
  Tabs,
  TextField,
  Typography
} from '@mui/material';
import TripMapPlanner, { MapStop } from '../components/TripMapPlanner';
import StepProgressBar from '../components/StepProgressBar';
import ItineraryPlanCard from '../components/ItineraryPlanCard';
import ItineraryComparison from '../components/ItineraryComparison';
import AiAssistantPanel from '../components/AiAssistantPanel';
import TripSummaryView from '../components/TripSummaryView';
import {
  createBooking,
  createTrip,
  dispatchBooking,
  fetchConfigs,
  generateItineraries,
  listBookings,
  listItineraries,
  listPlaces,
  selectItinerary
} from '../api/client';
import { fetchNearbyProviders, fetchRegions, RegionConfig } from '../api/regions';

type Place = {
  id: string;
  attributes: { name: string; latitude: number; longitude: number; region: string; category: string };
};

const DEFAULT_MAP_VIEW = { center: [12.45, 76.2] as [number, number], zoom: 8 };
const DEFAULT_PILOT_REGIONS = ['Coorg', 'Ooty', 'Hampi', 'Mysuru'];

function haversineKm(lat1: number, lon1: number, lat2: number, lon2: number) {
  const r = 6371;
  const dLat = ((lat2 - lat1) * Math.PI) / 180;
  const dLon = ((lon2 - lon1) * Math.PI) / 180;
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos((lat1 * Math.PI) / 180) * Math.cos((lat2 * Math.PI) / 180) * Math.sin(dLon / 2) ** 2;
  return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}

function inferRegionFromStops(stops: MapStop[], places: Place[]): string | null {
  for (const stop of stops) {
    if (stop.placeId) {
      const place = places.find((p) => p.id === stop.placeId);
      if (place?.attributes.region) return place.attributes.region;
    }
  }
  for (const stop of stops) {
    let nearest: Place | null = null;
    let nearestKm = Infinity;
    for (const place of places) {
      const km = haversineKm(
        stop.latitude,
        stop.longitude,
        place.attributes.latitude,
        place.attributes.longitude
      );
      if (km < nearestKm) {
        nearestKm = km;
        nearest = place;
      }
    }
    if (nearest && nearestKm <= 20) return nearest.attributes.region;
  }
  return null;
}

function computeActiveStep(
  stops: MapStop[],
  tripId: string | null,
  itineraries: unknown[],
  selectedPlanId: string | null
) {
  if (selectedPlanId) return 5;
  if (itineraries.length > 0) return 4;
  if (tripId) return 3;
  if (stops.length >= 2) return 2;
  return 1;
}

export default function TravellerHome() {
  const navigate = useNavigate();
  const [tab, setTab] = useState(0);
  const [regionConfigs, setRegionConfigs] = useState<RegionConfig[]>([]);
  const [pilotRegions, setPilotRegions] = useState<string[]>([]);
  const [nearbyProviders, setNearbyProviders] = useState<Array<{ id: string; businessName: string; category: string }>>([]);
  const [places, setPlaces] = useState<Place[]>([]);
  const [placesReady, setPlacesReady] = useState(false);
  const [stops, setStops] = useState<MapStop[]>([]);
  const [tripId, setTripId] = useState<string | null>(null);
  const [selectedPlanId, setSelectedPlanId] = useState<string | null>(null);
  const [itineraries, setItineraries] = useState<any[]>([]);
  const [bookings, setBookings] = useState<any[]>([]);
  const [days, setDays] = useState(3);
  const [groupSize, setGroupSize] = useState(2);
  const [budgetTier, setBudgetTier] = useState('standard');
  const [travelStyle, setTravelStyle] = useState('mixed');
  const [message, setMessage] = useState('');
  const [aiEnabled, setAiEnabled] = useState(false);
  const [aiOpen, setAiOpen] = useState(false);
  const [summaryPlanId, setSummaryPlanId] = useState<string | null>(null);
  const tripParamsRef = useRef<HTMLDivElement>(null);
  const itineraryListRef = useRef<HTMLDivElement>(null);

  const detectedRegion = useMemo(() => inferRegionFromStops(stops, places), [stops, places]);

  const mapView = useMemo(() => {
    if (!detectedRegion) return DEFAULT_MAP_VIEW;
    const cfg = regionConfigs.find((r) => r.name === detectedRegion);
    if (cfg) return { center: [cfg.centroidLat, cfg.centroidLng] as [number, number], zoom: 10 };
    return DEFAULT_MAP_VIEW;
  }, [detectedRegion, regionConfigs]);

  const activeStep = useMemo(
    () => computeActiveStep(stops, tripId, itineraries, selectedPlanId),
    [stops, tripId, itineraries, selectedPlanId]
  );

  const loadBookings = useCallback(() => {
    listBookings()
      .then((res) => setBookings(res.data || []))
      .catch(() => undefined);
  }, []);

  const reloadRegionCatalog = useCallback(() => {
    fetchRegions()
      .then((data) => {
        if (data.regions?.length) setRegionConfigs(data.regions);
      })
      .catch(() => undefined);
  }, []);

  useEffect(() => {
    reloadRegionCatalog();
    const onFocus = () => reloadRegionCatalog();
    window.addEventListener('focus', onFocus);
    return () => window.removeEventListener('focus', onFocus);
  }, [reloadRegionCatalog]);

  useEffect(() => {
    fetchConfigs()
      .then((cfg) => {
        if (Array.isArray(cfg.pilotRegions)) {
          setPilotRegions(cfg.pilotRegions as string[]);
          if (cfg.pilotRegions.length) {
            setRegionConfigs((prev) => {
              const liveNames = new Set(cfg.pilotRegions as string[]);
              return prev.map((r) => (liveNames.has(r.name) ? { ...r, status: 'LIVE' } : r));
            });
          }
        }
      })
      .catch(() => undefined);
    fetch('/api/config/features')
      .then((r) => r.json())
      .then((f) => setAiEnabled(Boolean(f.aiChat ?? f.aiEnrichment)))
      .catch(() => setAiEnabled(false));
    fetchRegions()
      .then(async (data) => {
        if (data.regions?.length) setRegionConfigs(data.regions);
        const regionNames = (data.regions || []).map((r) => r.name);
        const batches = await Promise.all(
          (regionNames.length ? regionNames : ['Coorg', 'Ooty', 'Hampi', 'Mysuru']).map((name) =>
            listPlaces(name).catch(() => ({ data: [] }))
          )
        );
        const byId = new Map<string, Place>();
        for (const batch of batches) {
          for (const place of batch.data || []) {
            byId.set(place.id, place);
          }
        }
        setPlaces([...byId.values()]);
      })
      .catch((e) => setMessage(String(e)))
      .finally(() => setPlacesReady(true));
    loadBookings();
  }, [loadBookings]);

  useEffect(() => {
    if (!detectedRegion) {
      setNearbyProviders([]);
      return;
    }
    fetchNearbyProviders(detectedRegion)
      .then((res) => setNearbyProviders(res.providers || []))
      .catch(() => setNearbyProviders([]));
  }, [detectedRegion, selectedPlanId, tripId]);

  useEffect(() => {
    if (tab !== 1) return;
    loadBookings();
    const id = window.setInterval(loadBookings, 10_000);
    return () => window.clearInterval(id);
  }, [tab, loadBookings]);

  const selectedRegionConfig = detectedRegion
    ? regionConfigs.find((r) => r.name === detectedRegion)
    : undefined;
  const liveRegionNames = pilotRegions.length > 0 ? pilotRegions : DEFAULT_PILOT_REGIONS;
  const regionIsLive = useMemo(() => {
    if (!detectedRegion) return false;
    if (liveRegionNames.includes(detectedRegion)) return true;
    if (!selectedRegionConfig) return true;
    return selectedRegionConfig.status === 'LIVE';
  }, [detectedRegion, liveRegionNames, selectedRegionConfig]);
  const canBook = Boolean(selectedPlanId && tripId && detectedRegion && regionIsLive);
  const mapPlaces = places.map((p) => ({
    id: p.id,
    name: p.attributes.name,
    latitude: p.attributes.latitude,
    longitude: p.attributes.longitude,
    category: p.attributes.category,
    region: p.attributes.region
  }));

  async function handleCreateTrip() {
    if (stops.length < 2) {
      setMessage('Add at least 2 stops to create your trip.');
      return;
    }
    if (!detectedRegion) {
      setMessage('Select places on the map — your destination region is detected from your route.');
      return;
    }
    try {
      const res = await createTrip({
        title: `${detectedRegion} adventure`,
        destinationRegion: detectedRegion,
        days,
        budgetTier,
        travelStyle,
        groupSize,
        startPoint: detectedRegion,
        waypoints: stops.map((s) => ({
          latitude: s.latitude,
          longitude: s.longitude,
          placeId: s.placeId,
          placeName: s.placeName
        }))
      });
      setTripId(res.data.id);
      setSelectedPlanId(null);
      setItineraries([]);
      setMessage('Trip saved! Now generate your plans.');
      tripParamsRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function handleGenerate() {
    if (!tripId) return;
    try {
      await generateItineraries(tripId);
      const res = await listItineraries(tripId);
      setItineraries(res.data || []);
      setMessage('Your plans are ready — pick one below.');
      itineraryListRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function handleSelectPlan(planId: string) {
    if (!tripId) return;
    try {
      await selectItinerary(planId);
      setSelectedPlanId(planId);
      setMessage("Great choice! Book when you're ready.");
    } catch (e) {
      setMessage(String(e));
    }
  }

  async function handleBookAndDispatch() {
    if (!tripId || !selectedPlanId) {
      setMessage('Select a plan before booking.');
      return;
    }
    try {
      const start = new Date();
      start.setDate(start.getDate() + 7);
      const bookingRes = await createBooking(tripId, start.toISOString());
      const bookingId = bookingRes.data.id;
      await dispatchBooking(bookingId);
      loadBookings();
      navigate(`/traveller/bookings/${bookingId}`);
    } catch (e) {
      setMessage(String(e));
    }
  }

  const planContent = (
    <Stack spacing={3}>
      {detectedRegion ? (
        <Stack direction="row" spacing={1} flexWrap="wrap" alignItems="center">
          <Chip label={`Planning in ${detectedRegion}`} color="primary" data-testid="detected-region" />
          {selectedRegionConfig?.state && (
            <Typography variant="body2" color="text.secondary">
              {selectedRegionConfig.state}
            </Typography>
          )}
        </Stack>
      ) : (
        <Alert severity="info" data-testid="map-region-hint">
          Tap places on the map to build your route. Your destination region is detected automatically from your
          selections.
        </Alert>
      )}

      {!placesReady && (
        <Typography variant="body2" color="text.secondary" data-testid="places-loading">
          Loading places…
        </Typography>
      )}
      {placesReady && places.length === 0 && (
        <Alert severity="warning" data-testid="places-empty">
          No places loaded yet — refresh or check your connection.
        </Alert>
      )}
      {placesReady && places.length > 0 && <span data-testid="places-loaded" style={{ display: 'none' }} />}

      {!detectedRegion && placesReady && places.length > 0 && (
        <Typography variant="body2" color="text.secondary" data-testid="place-count">
          {places.length} places across all regions — pick on the map to start
        </Typography>
      )}
      {detectedRegion && placesReady && (
        <Typography variant="body2" color="text.secondary" data-testid="region-place-count">
          {places.filter((p) => p.attributes.region === detectedRegion).length} places in {detectedRegion}
        </Typography>
      )}

      {detectedRegion && !regionIsLive && (
        <Alert severity="warning" data-testid="region-preview-notice">
          {detectedRegion} is coming soon — you can explore places on the map, but booking is not available yet.
        </Alert>
      )}

      {detectedRegion && regionIsLive && nearbyProviders.length === 0 && (
        <Alert severity="info" data-testid="region-no-providers">
          No verified providers listed for {detectedRegion} yet — you can still book; dispatch will match providers as they join.
        </Alert>
      )}

      {detectedRegion && nearbyProviders.length > 0 && (
        <Stack direction="row" spacing={1} flexWrap="wrap" data-testid="nearby-providers">
          <Typography variant="body2" color="text.secondary" sx={{ alignSelf: 'center' }}>
            Verified providers in {detectedRegion}:
          </Typography>
          {nearbyProviders.map((p) => (
            <Chip key={p.id} label={`${p.businessName} (${p.category})`} size="small" variant="outlined" />
          ))}
        </Stack>
      )}

      <TripMapPlanner places={mapPlaces} stops={stops} onStopsChange={setStops} mapView={mapView} />

      <Stack
        ref={tripParamsRef}
        direction="row"
        spacing={2}
        flexWrap="wrap"
        alignItems="center"
        sx={{
          p: 2,
          borderRadius: 2,
          bgcolor: 'background.paper',
          boxShadow: '0 4px 24px rgba(27, 73, 101, 0.08)'
        }}
      >
        <TextField
          label="Days"
          type="number"
          value={days}
          onChange={(e) => setDays(Number(e.target.value))}
          inputProps={{ 'data-testid': 'trip-days' }}
          sx={{ width: 100 }}
        />
        <TextField
          label="Travellers"
          type="number"
          value={groupSize}
          onChange={(e) => setGroupSize(Number(e.target.value))}
          inputProps={{ 'data-testid': 'trip-group-size' }}
          sx={{ width: 120 }}
        />
        <FormControl sx={{ minWidth: 140 }}>
          <InputLabel>Budget</InputLabel>
          <Select value={budgetTier} label="Budget" onChange={(e) => setBudgetTier(e.target.value)} data-testid="trip-budget">
            <MenuItem value="budget">Budget</MenuItem>
            <MenuItem value="standard">Standard</MenuItem>
            <MenuItem value="premium">Premium</MenuItem>
          </Select>
        </FormControl>
        <FormControl sx={{ minWidth: 140 }}>
          <InputLabel>Style</InputLabel>
          <Select value={travelStyle} label="Style" onChange={(e) => setTravelStyle(e.target.value)} data-testid="trip-style">
            <MenuItem value="relaxed">Relaxed</MenuItem>
            <MenuItem value="mixed">Mixed</MenuItem>
            <MenuItem value="adventure">Adventure</MenuItem>
          </Select>
        </FormControl>
        <Button
          variant="contained"
          onClick={handleCreateTrip}
          disabled={stops.length < 2 || !detectedRegion}
          data-testid="create-trip"
        >
          Create trip
        </Button>
        <Button variant="outlined" disabled={!tripId} onClick={handleGenerate} data-testid="generate-itineraries">
          Generate plans
        </Button>
      </Stack>

      {itineraries.length === 0 && tripId && (
        <Typography variant="body2" color="text.secondary">
          No plans yet — create a trip and generate plans
        </Typography>
      )}

      <ItineraryComparison>
        <Stack direction="row" spacing={2} flexWrap="wrap" data-testid="itinerary-list" ref={itineraryListRef}>
          {itineraries.map((plan: any) => (
            <ItineraryPlanCard
              key={plan.id}
              id={plan.id}
              variantName={plan.attributes.variantName}
              summary={plan.attributes.summary}
              totalCostPerPerson={plan.attributes.totalCostPerPerson}
              days={days}
              region={detectedRegion || 'Trip'}
              selected={selectedPlanId === plan.id}
              onSelect={() => handleSelectPlan(plan.id)}
              onViewSummary={() => setSummaryPlanId(plan.id)}
            />
          ))}
        </Stack>
      </ItineraryComparison>

      {itineraries.length > 0 && (
        <Stack direction="row" spacing={2} alignItems="center" flexWrap="wrap">
          <Button
            variant="contained"
            color="secondary"
            size="large"
            disabled={!canBook}
            onClick={handleBookAndDispatch}
            data-testid="book-dispatch"
          >
            Book & dispatch
          </Button>
          {!canBook && selectedPlanId && !regionIsLive && (
            <Typography variant="body2" color="text.secondary">
              Booking is not open for {detectedRegion} yet.
            </Typography>
          )}
          {!canBook && selectedPlanId && regionIsLive && !tripId && (
            <Typography variant="body2" color="text.secondary">
              Create your trip first, then book.
            </Typography>
          )}
          {!canBook && !selectedPlanId && tripId && (
            <Typography variant="body2" color="text.secondary">
              Select a plan above to enable booking.
            </Typography>
          )}
        </Stack>
      )}

      <TripSummaryView
        planId={summaryPlanId}
        open={!!summaryPlanId}
        onClose={() => setSummaryPlanId(null)}
      />
    </Stack>
  );

  const bookingsContent = (
    <Box data-testid="booking-list">
      <Typography variant="h5" sx={{ mb: 2, fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
        My bookings
      </Typography>
      {bookings.length === 0 && (
        <Alert severity="info">No bookings yet. Plan a trip and book when ready.</Alert>
      )}
      <Stack spacing={2}>
        {bookings.map((booking: any) => (
          <Alert
            key={booking.id}
            severity={
              booking.attributes?.status === 'CONFIRMED'
                ? 'success'
                : booking.attributes?.status === 'CANCELLED'
                  ? 'warning'
                  : 'info'
            }
            action={
              <Button
                size="small"
                onClick={() => navigate(`/traveller/bookings/${booking.id}`)}
                data-testid={`view-booking-${booking.id}`}
              >
                View status
              </Button>
            }
          >
            <Typography variant="subtitle2">Booking {booking.id.slice(0, 8)}</Typography>
            <Typography variant="body2">
              Status: {booking.attributes?.status || 'DRAFT'}
              {booking.attributes?.travelStartDate
                ? ` · Travel: ${new Date(booking.attributes.travelStartDate).toLocaleDateString()}`
                : ''}
            </Typography>
          </Alert>
        ))}
      </Stack>
    </Box>
  );

  return (
    <Stack spacing={3} data-testid="traveller-home">
      <Stack direction="row" justifyContent="space-between" alignItems="flex-start" flexWrap="wrap" gap={2}>
        <Typography variant="h4" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
          Plan your trip
        </Typography>
        <Box
          component="button"
          type="button"
          onClick={() => setAiOpen(true)}
          sx={{
            px: 1.5,
            py: 0.5,
            borderRadius: 2,
            fontSize: '0.8125rem',
            fontWeight: 600,
            border: 'none',
            cursor: 'pointer',
            bgcolor: aiEnabled ? 'success.light' : 'action.selected',
            color: aiEnabled ? 'success.dark' : 'text.secondary'
          }}
          data-testid="ai-status"
        >
          {aiEnabled ? 'AI plans: on · Ask Yaatraa' : 'AI assistant · Ask Yaatraa'}
        </Box>
      </Stack>

      <AiAssistantPanel region={detectedRegion || 'South India'} open={aiOpen} onClose={() => setAiOpen(false)} />

      <Tabs value={tab} onChange={(_, v) => setTab(v)}>
        <Tab label="Plan trip" data-testid="plan-tab" />
        <Tab label={`My bookings${bookings.length ? ` (${bookings.length})` : ''}`} data-testid="bookings-tab" />
      </Tabs>

      <StepProgressBar activeStep={activeStep} />

      {message && tab === 0 && (
        <Alert severity="info" data-testid="traveller-message">
          {message}
        </Alert>
      )}

      {tab === 0 ? planContent : bookingsContent}
    </Stack>
  );
}
