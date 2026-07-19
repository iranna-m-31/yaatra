import { useCallback, useEffect, useMemo, useState } from 'react';
import { Box, Button, Stack } from '@mui/material';
import UndoIcon from '@mui/icons-material/Undo';
import { MapContainer, Marker, Polyline, TileLayer, Tooltip, useMap, useMapEvents } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet.markercluster';
import markerIcon from 'leaflet/dist/images/marker-icon.png';
import markerShadow from 'leaflet/dist/images/marker-shadow.png';
import MapCategoryFilter from './MapCategoryFilter';
import RouteDrawer from './RouteDrawer';
import { cardShadow, glassPanelSx, mapCategoryColors } from '../theme/theme';

L.Icon.Default.mergeOptions({ iconUrl: markerIcon, shadowUrl: markerShadow });

const TILE_URL = 'https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png';
const ROUTE_COLOR = '#FF6B35';
const MAX_STOPS = 12;

export type MapPlace = {
  id: string;
  name: string;
  latitude: number;
  longitude: number;
  category?: string;
  region?: string;
};

export type MapStop = {
  latitude: number;
  longitude: number;
  placeId?: string;
  placeName?: string;
};

const DEFAULT_VIEW: { center: [number, number]; zoom: number } = {
  center: [12.45, 76.2],
  zoom: 8
};

const categoryIconChar: Record<string, string> = {
  temple: '⛩',
  fort: '🏰',
  heritage: '🏛',
  viewpoint: '👁',
  waterfall: '💧',
  beach: '🏖',
  market: '🛒',
  park: '🌲',
  garden: '🌸'
};

function numberedIcon(n: number) {
  return L.divIcon({
    className: '',
    html: `<div style="background:${ROUTE_COLOR};color:#fff;border-radius:50%;width:32px;height:32px;display:flex;align-items:center;justify-content:center;font-weight:700;font-size:13px;border:3px solid #fff;box-shadow:0 2px 8px rgba(0,0,0,.35)">${n}</div>`,
    iconSize: [32, 32],
    iconAnchor: [16, 16]
  });
}

function placeIcon(category?: string) {
  const key = category?.toLowerCase() || 'default';
  const color = mapCategoryColors[key] || mapCategoryColors.default;
  const glyph = categoryIconChar[key] || '●';
  return L.divIcon({
    className: '',
    html: `<div style="background:${color};width:36px;height:36px;border-radius:50%;border:3px solid #fff;box-shadow:0 2px 8px rgba(0,0,0,.25);display:flex;align-items:center;justify-content:center;font-size:16px">${glyph}</div>`,
    iconSize: [36, 36],
    iconAnchor: [18, 18]
  });
}

export function sameLocation(a: MapStop, b: MapStop) {
  if (a.placeId && b.placeId) return a.placeId === b.placeId;
  return Math.abs(a.latitude - b.latitude) < 0.0001 && Math.abs(a.longitude - b.longitude) < 0.0001;
}

export function isLoopClosed(stops: MapStop[]) {
  return stops.length >= 2 && sameLocation(stops[0], stops[stops.length - 1]);
}

function isDuplicate(stops: MapStop[], candidate: MapStop) {
  return stops.some((s) => sameLocation(s, candidate));
}

function appendReturnStop(stops: MapStop[]): MapStop[] {
  const first = stops[0];
  return [
    ...stops,
    {
      latitude: first.latitude,
      longitude: first.longitude,
      placeId: first.placeId,
      placeName: first.placeName ? `${first.placeName} (return)` : undefined
    }
  ].slice(0, MAX_STOPS);
}

function tryCloseLoop(stops: MapStop[], candidate: MapStop): MapStop[] | null {
  if (stops.length < 2 || isLoopClosed(stops) || !sameLocation(candidate, stops[0])) {
    return null;
  }
  return appendReturnStop(stops);
}

function addStopToRoute(stops: MapStop[], lat: number, lng: number, place?: MapPlace): MapStop[] {
  const candidate: MapStop = {
    latitude: lat,
    longitude: lng,
    placeId: place?.id,
    placeName: place?.name
  };

  const closed = tryCloseLoop(stops, candidate);
  if (closed) return closed;

  if (isDuplicate(stops, candidate)) return stops;

  return [...stops, candidate].slice(0, MAX_STOPS);
}

function MapClickPicker({ onPick }: { onPick: (lat: number, lng: number) => void }) {
  useMapEvents({
    click(e) {
      onPick(e.latlng.lat, e.latlng.lng);
    }
  });
  return null;
}

function MapRecenter({ center, zoom }: { center: [number, number]; zoom: number }) {
  const map = useMap();
  useEffect(() => {
    map.setView(center, zoom, { animate: true });
  }, [map, center, zoom]);
  return null;
}

function ClusteredPlaceMarkers({
  places,
  onPlaceClick
}: {
  places: MapPlace[];
  onPlaceClick: (place: MapPlace) => void;
}) {
  const map = useMap();

  useEffect(() => {
    const cluster = L.markerClusterGroup({
      showCoverageOnHover: false,
      maxClusterRadius: 50,
      iconCreateFunction: (clusterGroup) => {
        const count = clusterGroup.getChildCount();
        return L.divIcon({
          html: `<div style="background:#1B4965;color:#fff;border-radius:50%;width:40px;height:40px;display:flex;align-items:center;justify-content:center;font-weight:700;border:3px solid #fff;box-shadow:0 2px 8px rgba(0,0,0,.3)">${count}</div>`,
          className: '',
          iconSize: [40, 40]
        });
      }
    });

    places.forEach((p) => {
      const marker = L.marker([p.latitude, p.longitude], { icon: placeIcon(p.category) });
      marker.bindTooltip(p.name);
      marker.on('click', () => onPlaceClick(p));
      cluster.addLayer(marker);
    });

    map.addLayer(cluster);
    return () => {
      map.removeLayer(cluster);
    };
  }, [map, places, onPlaceClick]);

  return null;
}

function MapKeyboardNavigation({
  stops,
  onStopSelect,
  onStopRemove,
  onCloseLoop,
  onClear
}: {
  stops: MapStop[];
  onStopSelect: (index: number) => void;
  onStopRemove: (index: number) => void;
  onCloseLoop: () => void;
  onClear: () => void;
}) {
  const map = useMap();

  useEffect(() => {
    const container = map.getContainer();
    const handleKeyDown = (e: KeyboardEvent) => {
      // Only handle keys when map is focused
      if (!container.contains(document.activeElement)) return;

      switch (e.key) {
        case 'ArrowRight':
        case 'ArrowDown':
          e.preventDefault();
          if (stops.length > 0) {
            onStopSelect((stops.indexOf(document.activeElement as unknown as MapStop) + 1) % stops.length);
          }
          break;
        case 'ArrowLeft':
        case 'ArrowUp':
          e.preventDefault();
          if (stops.length > 0) {
            onStopSelect((stops.indexOf(document.activeElement as unknown as MapStop) - 1 + stops.length) % stops.length);
          }
          break;
        case 'Enter':
        case ' ':
          e.preventDefault();
          if (!isLoopClosed(stops) && stops.length >= 2) {
            onCloseLoop();
          }
          break;
        case 'Delete':
        case 'Backspace':
          e.preventDefault();
          if (stops.length > 0) {
            onStopRemove(stops.length - 1);
          }
          break;
        case 'Escape':
          e.preventDefault();
          if (stops.length > 0) {
            onClear();
          }
          break;
      }
    };

    container.addEventListener('keydown', handleKeyDown);
    return () => container.removeEventListener('keydown', handleKeyDown);
  }, [map, stops, onStopSelect, onStopRemove, onCloseLoop, onClear]);

  return null;
}

type Props = {
  places: MapPlace[];
  stops: MapStop[];
  onStopsChange: (stops: MapStop[] | ((prev: MapStop[]) => MapStop[])) => void;
  mapView?: { center: [number, number]; zoom: number };
};

export default function TripMapPlanner({ places, stops, onStopsChange, mapView }: Props) {
  const view = mapView ?? DEFAULT_VIEW;
  const [categoryFilter, setCategoryFilter] = useState('all');
  const filteredPlaces = useMemo(
    () =>
      categoryFilter === 'all'
        ? places
        : places.filter((p) => p.category?.toLowerCase() === categoryFilter),
    [places, categoryFilter]
  );
  const polyline = useMemo(
    () => stops.map((s) => [s.latitude, s.longitude] as [number, number]),
    [stops]
  );
  const loopClosed = isLoopClosed(stops);

  const updateStops = useCallback(
    (updater: (prev: MapStop[]) => MapStop[]) => {
      onStopsChange((prev) => updater(prev));
    },
    [onStopsChange]
  );

  const addStop = useCallback(
    (lat: number, lng: number, place?: MapPlace) => {
      updateStops((prev) => addStopToRoute(prev, lat, lng, place));
    },
    [updateStops]
  );

  const returnToStart = useCallback(() => {
    updateStops((prev) => {
      if (prev.length < 2 || isLoopClosed(prev)) return prev;
      return appendReturnStop(prev);
    });
  }, [updateStops]);

  function removeStop(index: number) {
    updateStops((prev) => prev.filter((_, i) => i !== index));
  }

  function undoLast() {
    updateStops((prev) => (prev.length > 0 ? prev.slice(0, -1) : prev));
  }

  function clearRoute() {
    onStopsChange([]);
  }

  const handlePlaceClick = useCallback(
    (place: MapPlace) => addStop(place.latitude, place.longitude, place),
    [addStop]
  );

  return (
    <Stack spacing={1}>
      <Box sx={{ ...glassPanelSx, p: 1.5 }}>
        <MapCategoryFilter value={categoryFilter} onChange={setCategoryFilter} />
      </Box>
      <Stack direction={{ xs: 'column', md: 'row' }} spacing={2}>
        <Box
          sx={{
            flex: 1,
            height: { xs: 360, md: 560 },
            borderRadius: 2,
            overflow: 'hidden',
            boxShadow: cardShadow,
            position: 'relative',
            outline: 'none'
          }}
          data-testid="trip-map"
          tabIndex={0}
        >
          <MapContainer center={view.center} zoom={view.zoom} style={{ height: '100%', width: '100%' }}>
            <TileLayer
              url={TILE_URL}
              attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> &copy; <a href="https://carto.com/">CARTO</a>'
            />
            <MapRecenter center={view.center} zoom={view.zoom} />
            <MapClickPicker onPick={(lat, lng) => addStop(lat, lng)} />
            <ClusteredPlaceMarkers places={filteredPlaces} onPlaceClick={handlePlaceClick} />
            {stops.map((stop, index) => (
              <Marker
                key={`${stop.latitude}-${stop.longitude}-${index}`}
                position={[stop.latitude, stop.longitude]}
                icon={numberedIcon(index + 1)}
                data-testid={`waypoint-${index}`}
                eventHandlers={{
                  click: () => {
                    if (index === 0 && stops.length >= 2 && !loopClosed) {
                      returnToStart();
                    }
                  }
                }}
              >
                <Tooltip>{stop.placeName || `Stop ${index + 1}`}</Tooltip>
              </Marker>
            ))}
            {polyline.length > 1 && <Polyline positions={polyline} color={ROUTE_COLOR} weight={4} />}
            <MapKeyboardNavigation
              stops={stops}
              onStopSelect={() => {}} // Stop selection via keyboard - could be enhanced
              onStopRemove={removeStop}
              onCloseLoop={returnToStart}
              onClear={clearRoute}
            />
          </MapContainer>
        </Box>
        <Box sx={{ ...glassPanelSx, minWidth: 280, maxWidth: 320, p: 2 }}>
          <RouteDrawer
            stops={stops}
            loopClosed={loopClosed}
            onRemove={removeStop}
            onReturnToStart={returnToStart}
          />
          <Stack direction="row" spacing={1} sx={{ mt: 1.5 }}>
            <Button size="small" startIcon={<UndoIcon />} onClick={undoLast} disabled={!stops.length} data-testid="undo-stop">
              Undo
            </Button>
            <Button size="small" onClick={clearRoute} disabled={!stops.length} data-testid="clear-route">
              Clear route
            </Button>
          </Stack>
          {stops.length > 0 && stops.length < 2 && (
            <Box component="span" sx={{ display: 'block', mt: 1, fontSize: '0.75rem', color: 'warning.main' }} data-testid="need-more-stops">
              Add 1 more stop to continue
            </Box>
          )}
        </Box>
      </Stack>
      <Box sx={{ position: 'fixed', left: -9999, top: 0, width: 1, height: 1, overflow: 'hidden' }} aria-hidden>
        {places.map((p) => (
          <button
            key={p.id}
            type="button"
            data-testid={`place-picker-${p.id}`}
            data-region={p.region || ''}
            onClick={() => addStop(p.latitude, p.longitude, p)}
          >
            {p.name}
          </button>
        ))}
      </Box>
    </Stack>
  );
}
