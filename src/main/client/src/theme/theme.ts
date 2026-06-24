import { createTheme } from '@mui/material/styles';

declare module '@mui/material/styles' {
  interface Palette {
    accent: Palette['primary'];
  }
  interface PaletteOptions {
    accent?: PaletteOptions['primary'];
  }
}

export const cardShadow = '0 4px 24px rgba(27, 73, 101, 0.08)';

export const glassPanelSx = {
  background: 'rgba(255, 255, 255, 0.72)',
  backdropFilter: 'blur(20px)',
  borderRadius: 16,
  border: '1px solid rgba(255, 255, 255, 0.5)',
  boxShadow: '0 2px 12px rgba(0, 0, 0, 0.15)'
} as const;

export const heroGradient = 'linear-gradient(135deg, #FF6B35 0%, #FFD166 50%, #06D6A0 100%)';

export const theme = createTheme({
  palette: {
    mode: 'light',
    primary: { main: '#FF6B35', contrastText: '#FFFFFF' },
    secondary: { main: '#1B4965', contrastText: '#FFFFFF' },
    accent: { main: '#06D6A0', contrastText: '#0F1419' },
    error: { main: '#EF476F' },
    warning: { main: '#FFD166' },
    info: { main: '#185FA5' },
    success: { main: '#06D6A0' },
    background: { default: '#FAFBFC', paper: '#FFFFFF' },
    text: { primary: '#0F1419', secondary: '#5C6770' }
  },
  typography: {
    fontFamily: '"Inter", "Roboto", "Helvetica", "Arial", sans-serif',
    h4: { fontFamily: '"Plus Jakarta Sans", sans-serif', fontWeight: 700, fontSize: '2rem' },
    h5: { fontFamily: '"Plus Jakarta Sans", sans-serif', fontWeight: 600, fontSize: '1.5rem' },
    h6: { fontFamily: '"Plus Jakarta Sans", sans-serif', fontWeight: 600, fontSize: '1.25rem' },
    subtitle1: { fontWeight: 600, fontFamily: '"Plus Jakarta Sans", sans-serif' },
    subtitle2: { fontWeight: 600, fontFamily: '"Plus Jakarta Sans", sans-serif' },
    button: { fontWeight: 600, textTransform: 'none' }
  },
  shape: { borderRadius: 12 },
  components: {
    MuiAppBar: {
      styleOverrides: {
        root: {
          background: 'linear-gradient(135deg, #FF6B35 0%, #FFD166 100%)',
          boxShadow: 'none'
        }
      }
    },
    MuiButton: {
      styleOverrides: {
        root: {
          borderRadius: 12,
          minHeight: 44,
          textTransform: 'none',
          fontWeight: 600,
          boxShadow: 'none',
          '&:hover': { boxShadow: '0 4px 12px rgba(255, 107, 53, 0.3)' }
        },
        containedPrimary: {
          background: 'linear-gradient(135deg, #FF6B35 0%, #FF8C5A 100%)'
        }
      }
    },
    MuiCard: {
      styleOverrides: {
        root: {
          borderRadius: 16,
          boxShadow: cardShadow,
          border: '1px solid rgba(232, 236, 240, 0.8)'
        }
      }
    },
    MuiChip: {
      styleOverrides: {
        root: { borderRadius: 8, fontWeight: 600 }
      }
    },
    MuiTextField: {
      defaultProps: { variant: 'outlined' }
    }
  }
});

export const mapCategoryColors: Record<string, string> = {
  temple: '#9B5DE5',
  fort: '#F15BB5',
  heritage: '#F15BB5',
  viewpoint: '#00BBF9',
  waterfall: '#00F5D4',
  beach: '#FEE440',
  market: '#FF6B35',
  park: '#06D6A0',
  garden: '#06D6A0',
  default: '#FF6B35'
};

export const bookingStatusColor: Record<string, 'default' | 'warning' | 'info' | 'success' | 'error'> = {
  DISPATCHING: 'warning',
  PARTIALLY_CONFIRMED: 'info',
  CONFIRMED: 'success',
  CANCELLED: 'error',
  DRAFT: 'default'
};

export const regionHeroImages: Record<string, string> = {
  Coorg: 'linear-gradient(135deg, #1B4965 0%, #06D6A0 100%)',
  Ooty: 'linear-gradient(135deg, #185FA5 0%, #00BBF9 100%)',
  Hampi: 'linear-gradient(135deg, #FF6B35 0%, #FFD166 100%)',
  Mysuru: 'linear-gradient(135deg, #9B5DE5 0%, #F15BB5 100%)',
  Gokarna: 'linear-gradient(135deg, #00BBF9 0%, #FEE440 100%)',
  Kodaikanal: 'linear-gradient(135deg, #1B4965 0%, #06D6A0 100%)',
  Pondicherry: 'linear-gradient(135deg, #FF6B35 0%, #EF476F 100%)',
  Munnar: 'linear-gradient(135deg, #06D6A0 0%, #1B4965 100%)',
  Wayanad: 'linear-gradient(135deg, #2E7D32 0%, #06D6A0 100%)',
  Alleppey: 'linear-gradient(135deg, #185FA5 0%, #00F5D4 100%)'
};
