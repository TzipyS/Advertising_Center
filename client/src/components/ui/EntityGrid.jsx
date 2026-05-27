import { Box } from '@mui/material';

const EntityGrid = ({
  children,
  columns = { xs: '1fr', sm: '1fr 1fr', md: '1fr 1fr 1fr' },
  sx,
}) => {
  return (
    <Box
      sx={{
        display: 'grid',
        gridTemplateColumns: columns,
        gap: { xs: 1, sm: 1.5, md: 2 },
        ...sx,
      }}
    >
      {children}
    </Box>
  );
};

export default EntityGrid;
