import { Box, Card, CardContent } from '@mui/material';

const EntityCard = ({ children, actions, accentColor, sx, contentSx, actionsSx, ...props }) => {
  return (
    <Card
      sx={{
        height: '100%',
        display: 'flex',
        flexDirection: 'column',
        ...(accentColor ? { borderRight: `4px solid ${accentColor}` } : null),
        ...sx,
      }}
      {...props}
    >
      <CardContent
        sx={{
          flexGrow: 1,
          p: { xs: 1.25, sm: 2 },
          '&:last-child': { pb: { xs: 1.25, sm: 2 } },
          ...contentSx,
        }}
      >
        {children}
      </CardContent>

      {actions ? (
        <Box
          sx={{
            px: { xs: 1.25, sm: 2 },
            pb: { xs: 1.25, sm: 2 },
            pt: 0,
            display: 'flex',
            justifyContent: 'flex-end',
            gap: 0.5,
            flexWrap: 'wrap',
            ...actionsSx,
          }}
        >
          {actions}
        </Box>
      ) : null}
    </Card>
  );
};

export default EntityCard;
