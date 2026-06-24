import { Chip, Stack } from '@mui/material';

const FILTERS = [
  { id: 'all', label: 'All' },
  { id: 'temple', label: 'Temples' },
  { id: 'fort', label: 'Forts' },
  { id: 'viewpoint', label: 'Viewpoints' },
  { id: 'waterfall', label: 'Waterfalls' },
  { id: 'beach', label: 'Beaches' },
  { id: 'market', label: 'Markets' },
  { id: 'park', label: 'Parks' }
];

type Props = {
  value: string;
  onChange: (category: string) => void;
};

export default function MapCategoryFilter({ value, onChange }: Props) {
  return (
    <Stack
      direction="row"
      spacing={1}
      sx={{
        overflowX: 'auto',
        py: 1,
        px: 0.5,
        '&::-webkit-scrollbar': { display: 'none' }
      }}
      data-testid="map-category-filter"
    >
      {FILTERS.map((f) => (
        <Chip
          key={f.id}
          label={f.label}
          size="small"
          variant={value === f.id ? 'filled' : 'outlined'}
          color={value === f.id ? 'primary' : 'default'}
          onClick={() => onChange(f.id)}
          data-testid={`filter-${f.id}`}
          sx={{ flexShrink: 0 }}
        />
      ))}
    </Stack>
  );
}
