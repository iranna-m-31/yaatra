import { Button, IconButton, List, ListItem, ListItemText, Stack, Typography } from '@mui/material';
import DeleteOutlineIcon from '@mui/icons-material/DeleteOutline';
import type { MapStop } from './TripMapPlanner';

type Props = {
  stops: MapStop[];
  loopClosed: boolean;
  onRemove: (index: number) => void;
  onReturnToStart: () => void;
};

export default function RouteDrawer({ stops, loopClosed, onRemove, onReturnToStart }: Props) {
  const canReturn = stops.length >= 2 && !loopClosed;

  return (
    <Stack spacing={1} data-testid="route-drawer">
      <Typography variant="subtitle1" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
        Your route · {stops.length} stops
      </Typography>
      <Typography variant="body2" color="text.secondary">
        Tap places on the map to build your route. Your region is detected from your selections.
      </Typography>
      {canReturn && (
        <Button
          size="small"
          variant="outlined"
          onClick={onReturnToStart}
          data-testid="return-to-start"
        >
          Return to start
        </Button>
      )}
      {loopClosed && (
        <Typography variant="body2" color="success.main" data-testid="loop-closed">
          Route returns to your starting point
        </Typography>
      )}
      <List dense data-testid="stop-list">
        {stops.length === 0 && (
          <ListItem>
            <ListItemText primary="Build your route" secondary="Tap places on the map to get started" />
          </ListItem>
        )}
        {stops.map((stop, index) => (
          <ListItem
            key={`${index}-${stop.latitude}`}
            data-testid={`stop-item-${index}`}
            secondaryAction={
              <IconButton
                edge="end"
                onClick={() => onRemove(index)}
                aria-label="remove stop"
                data-testid={`remove-stop-${index}`}
              >
                <DeleteOutlineIcon fontSize="small" />
              </IconButton>
            }
          >
            <ListItemText
              primary={`${index + 1}. ${stop.placeName || `${stop.latitude.toFixed(3)}, ${stop.longitude.toFixed(3)}`}`}
            />
          </ListItem>
        ))}
      </List>
    </Stack>
  );
}
