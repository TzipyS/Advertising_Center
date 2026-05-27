import { Box } from '@mui/material';

const PageShell = ({ children, sx, ...props }) => {
  return (
    <Box
      dir="rtl"
      sx={{
        p: { xs: 0.75, sm: 2, md: 3 },
        minHeight: 'auto',
        width: '100%',
        maxWidth: '100%',
        overflowX: 'hidden',
        ...sx,
      }}
      {...props}
    >
      {children}
    </Box>
  );
};

export default PageShell;
