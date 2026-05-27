import { useEffect, useMemo, useRef, useState } from 'react';
import { Alert, Box, Button, CircularProgress, Stack, Typography } from '@mui/material';
import { API_BASE_URL, checkZone } from '../api.js';
import PageShell from './ui/PageShell.jsx';
import EntityGrid from './ui/EntityGrid.jsx';
import EntityCard from './ui/EntityCard.jsx';
import PublishFlowDialog from './zones/PublishFlowDialog.jsx';

const ZONES = [1, 2, 3, 4];

const zonePalette = (zone) => {
  switch (zone) {
    case 1:
      return { from: '#6d5efc', to: '#00d4ff' };
    case 2:
      return { from: '#ff3d71', to: '#ffb703' };
    case 3:
      return { from: '#22c55e', to: '#0ea5e9' };
    default:
      return { from: '#a855f7', to: '#ff3d71' };
  }
};

const Home = () => {
  const [zones, setZones] = useState(() => ({
    1: { loading: true, error: '', data: undefined },
    2: { loading: true, error: '', data: undefined },
    3: { loading: true, error: '', data: undefined },
    4: { loading: true, error: '', data: undefined },
  }));
  const [publishZone, setPublishZone] = useState(null);
  const publishZonePalette = useMemo(() => (publishZone ? zonePalette(publishZone) : null), [publishZone]);
  const initialLoadDoneRef = useRef(false);

  const refreshZone = async (zone) => {
    setZones((current) => ({
      ...current,
      [zone]: { ...current[zone], loading: true, error: '' },
    }));
    try {
      const result = await checkZone(zone);
      setZones((current) => ({
        ...current,
        [zone]: { loading: false, error: '', data: result },
      }));
    } catch (err) {
      setZones((current) => ({
        ...current,
        [zone]: { loading: false, error: err.message || 'הבדיקה נכשלה', data: undefined },
      }));
    }
  };

  useEffect(() => {
    // React StrictMode in dev mounts twice; guard so we don't increment entries twice per reload.
    if (initialLoadDoneRef.current) return;
    initialLoadDoneRef.current = true;

    ZONES.forEach((zone) => {
      refreshZone(zone);
    });
  }, []);

  return (
    <PageShell
      sx={{
        p: 0,
        height: { xs: 'calc(100dvh - 64px)', md: 'calc(100dvh - 72px)' },
        overflowY: 'auto',
      }}
    >
      <EntityGrid
        columns={{ xs: '1fr', md: '1fr 1fr' }}
        sx={{
          gap: { xs: 0.5, sm: 0.75, md: 1 },
          p: { xs: 0.5, sm: 0.75, md: 1 },
        }}
      >
        {ZONES.map((zone) => {
          const state = zones[zone];
          const hasAd = state?.data && state.data.imageUrl;
          const palette = zonePalette(zone);
          return (
            <EntityCard
              key={zone}
              accentColor={hasAd ? '#22c55e' : '#ff3d71'}
              contentSx={{
                p: 0,
                position: 'relative',
                height: '100%',
                minHeight: 0,
                flexGrow: 1,
                '&:last-child': { pb: 0 },
              }}
              sx={{
                cursor: 'pointer',
                overflow: 'hidden',
                borderRadius: 4,
                position: 'relative',
                height: 'auto',
                aspectRatio: '1 / 1',
                width: '100%',
                bgcolor: '#0b1220',
                border: '1px solid rgba(255,255,255,0.12)',
                color: '#fff',
                '&::before': {
                  content: '""',
                  position: 'absolute',
                  inset: 0,
                  background: `linear-gradient(135deg, ${palette.from} 0%, ${palette.to} 52%, rgba(11,18,32,0.95) 100%)`,
                  opacity: hasAd ? 0 : 0.65,
                  transition: 'opacity 240ms ease',
                },
                '&::after': {
                  content: '""',
                  position: 'absolute',
                  inset: 0,
                  background:
                    'radial-gradient(680px 260px at 70% 20%, rgba(255,255,255,0.14) 0%, rgba(255,255,255,0) 60%)',
                  pointerEvents: 'none',
                },
                '&:hover::before': {
                  opacity: hasAd ? 0 : 0.58,
                },
                ...(hasAd
                  ? {
                      '&::after': { opacity: 0 },
                    }
                  : null),
              }}
              onClick={() => {
                if (state.loading) return;
                if (state.data === null) {
                  setPublishZone(zone);
                }
              }}
            >
              <Box sx={{ position: 'absolute', inset: 0, zIndex: 1, display: 'flex', flexDirection: 'column' }}>
                {hasAd ? (
                  <Box sx={{ position: 'absolute', inset: 0, overflow: 'hidden' }}>
                    <Box
                      component="img"
                      src={`${API_BASE_URL}${state.data.imageUrl}`}
                      alt=""
                      aria-hidden
                      sx={{
                        position: 'absolute',
                        inset: 0,
                        width: '100%',
                        height: '100%',
                        objectFit: 'cover',
                        objectPosition: 'center',
                        transform: 'scale(1.1)',
                        filter: 'blur(20px) saturate(1.15)',
                        opacity: 0.9,
                        pointerEvents: 'none',
                      }}
                    />
                    <Box
                      component="img"
                      src={`${API_BASE_URL}${state.data.imageUrl}`}
                      alt=""
                      sx={{
                        position: 'absolute',
                        inset: 0,
                        width: '100%',
                        height: '100%',
                        objectFit: 'contain',
                        objectPosition: 'center',
                        display: 'block',
                      }}
                    />
                  </Box>
                ) : null}

                {state.loading ? (
                  <Stack
                    direction="row"
                    spacing={1}
                    alignItems="center"
                    justifyContent="center"
                    sx={{ flex: 1, p: 2 }}
                  >
                    <CircularProgress size={22} sx={{ color: 'rgba(255,255,255,0.85)' }} />
                    <Typography variant="body2" sx={{ opacity: 0.9 }}>
                      טוען פרסומת...
                    </Typography>
                  </Stack>
                ) : null}

                {state.error ? (
                  <Alert
                    severity="error"
                    sx={{
                      m: 2,
                      bgcolor: 'rgba(239,68,68,0.15)',
                      color: '#fff',
                      border: '1px solid rgba(239,68,68,0.35)',
                    }}
                  >
                    {state.error}
                  </Alert>
                ) : null}

                {state.data === null && !state.loading && !state.error ? (
                  <Stack
                    spacing={1.25}
                    sx={{
                      flex: 1,
                      p: 2,
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                    }}
                  >
                    <Button
                      variant="contained"
                      onClick={(e) => { e.stopPropagation(); setPublishZone(zone); }}
                      sx={{
                        fontSize: { xs: '1.05rem', sm: '1.15rem', md: '1.25rem' },
                        px: { xs: 3.5, sm: 4.5, md: 5.5 },
                        py: { xs: 1.4, sm: 1.6, md: 1.8 },
                        borderRadius: 999,
                        background: 'linear-gradient(135deg, #6d5efc 0%, #ff3d71 55%, #ffb703 100%)',
                        color: '#ffffff',
                        fontWeight: 900,
                        letterSpacing: 0.4,
                        textShadow: '0 6px 18px rgba(0,0,0,0.35)',
                        boxShadow:
                          '0 22px 90px rgba(255, 61, 113, 0.35), 0 12px 40px rgba(109, 94, 252, 0.25)',
                        border: '1px solid rgba(255,255,255,0.22)',
                        '@keyframes pulseGlow': {
                          '0%': {
                            transform: 'scale(1)',
                            filter: 'saturate(1.05) brightness(1)',
                            boxShadow:
                              '0 22px 80px rgba(255, 61, 113, 0.22), 0 10px 34px rgba(109, 94, 252, 0.18)',
                          },
                          '50%': {
                            transform: 'scale(1.06)',
                            filter: 'saturate(1.25) brightness(1.08)',
                            boxShadow:
                              '0 28px 110px rgba(255, 61, 113, 0.55), 0 14px 44px rgba(109, 94, 252, 0.35)',
                          },
                          '100%': {
                            transform: 'scale(1)',
                            filter: 'saturate(1.05) brightness(1)',
                            boxShadow:
                              '0 22px 80px rgba(255, 61, 113, 0.22), 0 10px 34px rgba(109, 94, 252, 0.18)',
                          },
                        },
                        animation: 'pulseGlow 1.15s ease-in-out infinite',
                        '&:hover': {
                          animationPlayState: 'paused',
                          transform: 'scale(1.06)',
                          filter: 'saturate(1.3) brightness(1.1)',
                          boxShadow:
                            '0 30px 130px rgba(255, 61, 113, 0.6), 0 16px 52px rgba(109, 94, 252, 0.4)',
                        },
                        '@media (prefers-reduced-motion: reduce)': {
                          animation: 'none',
                        },
                      }}
                    >
                      פרסמי כאן
                    </Button>
                  </Stack>
                ) : null}
              </Box>
            </EntityCard>
          );
        })}
      </EntityGrid>

      <PublishFlowDialog
        zone={publishZone}
        open={Boolean(publishZone)}
        onClose={() => setPublishZone(null)}
        palette={publishZonePalette}
        onPublished={(uploadResponse) => {
          if (!publishZone) return;
          setZones((current) => ({
            ...current,
            [publishZone]: {
              loading: false,
              error: '',
              data: {
                imageName: uploadResponse.imageName,
                imageUrl: uploadResponse.imageUrl,
                currentEntries: 0,
                remainingEntries: undefined,
                remainingDays: undefined,
              },
            },
          }));
          refreshZone(publishZone);
        }}
      />
    </PageShell>
  );
};

export default Home;
