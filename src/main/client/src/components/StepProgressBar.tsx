import { Box, Stack, Typography } from '@mui/material';
import CheckIcon from '@mui/icons-material/Check';

const STEPS = [
  { id: 1, label: 'Pick stops' },
  { id: 2, label: 'Create trip' },
  { id: 3, label: 'Generate plans' },
  { id: 4, label: 'Select plan' },
  { id: 5, label: 'Book' }
];

type Props = {
  activeStep: number;
};

export default function StepProgressBar({ activeStep }: Props) {
  return (
    <Stack
      direction="row"
      alignItems="center"
      spacing={0}
      sx={{ width: '100%', py: 1 }}
      data-testid="trip-steps"
    >
      {STEPS.map((step, index) => {
        const complete = activeStep > step.id;
        const active = activeStep === step.id;
        return (
          <Box key={step.id} sx={{ display: 'flex', alignItems: 'center', flex: index < STEPS.length - 1 ? 1 : 0 }}>
            <Stack alignItems="center" spacing={0.5} sx={{ minWidth: 72 }}>
              <Box
                sx={{
                  width: 32,
                  height: 32,
                  borderRadius: '50%',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  bgcolor: complete || active ? 'primary.main' : 'transparent',
                  border: complete || active ? 'none' : '2px solid',
                  borderColor: 'divider',
                  color: complete || active ? 'primary.contrastText' : 'text.secondary'
                }}
              >
                {complete ? <CheckIcon sx={{ fontSize: 18 }} /> : step.id}
              </Box>
              <Typography
                variant="caption"
                color={active ? 'primary.main' : 'text.secondary'}
                sx={{ fontWeight: active ? 600 : 400, textAlign: 'center' }}
              >
                {step.label}
              </Typography>
            </Stack>
            {index < STEPS.length - 1 && (
              <Box
                sx={{
                  flex: 1,
                  height: 2,
                  mx: 1,
                  bgcolor: complete ? 'primary.main' : 'divider',
                  borderRadius: 1
                }}
              />
            )}
          </Box>
        );
      })}
    </Stack>
  );
}
