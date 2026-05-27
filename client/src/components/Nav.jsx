import {
  AppBar,
  Box,
  Toolbar,
  Typography,
} from '@mui/material';

const Nav = () => {
  return (
    <>
      <AppBar position="sticky" elevation={0}>
        <Toolbar sx={{ gap: 1, px: { xs: 1, sm: 2 } }}>
          <Typography
            variant="h6"
            sx={{
              flexGrow: 1,
              color: '#fff',
              fontWeight: 900,
              letterSpacing: 1.2,
              display: 'flex',
              alignItems: 'center',
              gap: 1,
            }}
          >
            <Box
              aria-hidden="true"
              sx={{
                width: 34,
                height: 34,
                borderRadius: 2.2,
                display: 'grid',
                placeItems: 'center',
                background:
                  'linear-gradient(135deg, rgba(109,94,252,1) 0%, rgba(255,61,113,1) 55%, rgba(245,158,11,1) 100%)',
                boxShadow: '0 10px 22px rgba(0,0,0,0.35)',
              }}
            >
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                <path
                  d="M7 12.5V9.25C7 7.45507 8.45507 6 10.25 6H17.5C18.8807 6 20 7.11929 20 8.5V15.5C20 16.8807 18.8807 18 17.5 18H10.25C8.45507 18 7 16.5449 7 14.75V12.5Z"
                  stroke="white"
                  strokeWidth="1.8"
                  strokeLinejoin="round"
                />
                <path
                  d="M4 10.5L7 12.5L4 14.5V10.5Z"
                  fill="white"
                  opacity="0.95"
                />
                <path
                  d="M10 10H16"
                  stroke="white"
                  strokeWidth="1.8"
                  strokeLinecap="round"
                  opacity="0.9"
                />
                <path
                  d="M10 14H14"
                  stroke="white"
                  strokeWidth="1.8"
                  strokeLinecap="round"
                  opacity="0.9"
                />
              </svg>
            </Box>
            <span style={{ opacity: 0.92 }}>Ad</span>
            <span style={{ color: 'rgba(255,61,113,0.95)', fontWeight: 950, letterSpacing: 1.6 }}>Pulse</span>
          </Typography>
        </Toolbar>
      </AppBar>
    </>
  );
};

export default Nav;
