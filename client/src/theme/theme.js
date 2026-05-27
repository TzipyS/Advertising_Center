import { createTheme } from '@mui/material/styles';

export const theme = createTheme({
  direction: 'rtl',
  palette: {
    mode: 'dark',
    primary: { main: '#ff3d71' },
    secondary: { main: '#6d5efc' },
    success: { main: '#22c55e' },
    warning: { main: '#f59e0b' },
    error: { main: '#ef4444' },
    background: {
      default: '#070b14',
      paper: '#0b1220',
    },
    text: {
      primary: '#e5e7eb',
      secondary: '#94a3b8',
    },
    divider: 'rgba(148, 163, 184, 0.18)',
  },
  shape: {
    borderRadius: 16,
  },
  typography: {
    fontFamily: '"Assistant", system-ui, -apple-system, "Segoe UI", sans-serif',
    h4: { fontWeight: 900, letterSpacing: -0.5 },
    h5: { fontWeight: 800 },
    h6: { fontWeight: 800 },
    button: { fontWeight: 800, textTransform: 'none' },
  },
  components: {
    MuiAppBar: {
      styleOverrides: {
        root: {
          background: 'rgba(7, 11, 20, 0.72)',
          backdropFilter: 'blur(14px)',
          WebkitBackdropFilter: 'blur(14px)',
          boxShadow: '0 1px 0 rgba(148, 163, 184, 0.12)',
          border: 0,
        },
      },
    },
    MuiCssBaseline: {
      styleOverrides: {
        body: {
          background:
            'radial-gradient(1100px 420px at 85% 0%, rgba(255,61,113,0.14) 0%, rgba(255,61,113,0) 55%),' +
            'radial-gradient(900px 420px at 15% 0%, rgba(109,94,252,0.14) 0%, rgba(109,94,252,0) 55%),' +
            'linear-gradient(180deg, #070b14 0%, #070b14 100%)',
        },
      },
    },
    MuiPaper: {
      defaultProps: { elevation: 0 },
      styleOverrides: {
        root: {
          border: '1px solid rgba(148, 163, 184, 0.16)',
          backgroundImage: 'none',
        },
      },
    },
    MuiCard: {
      defaultProps: { elevation: 0 },
      styleOverrides: {
        root: {
          backgroundImage: 'none',
          border: '1px solid rgba(148, 163, 184, 0.16)',
          transition: 'box-shadow 0.2s ease, transform 0.2s ease',
          '@media (min-width: 600px)': {
            '&:hover': {
              boxShadow: '0 14px 40px rgba(0, 0, 0, 0.35)',
              transform: 'translateY(-3px)',
            },
          },
        },
      },
    },
    MuiButton: {
      styleOverrides: {
        root: {
          minHeight: 40,
        },
      },
    },
  },
});
