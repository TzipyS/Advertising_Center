import { useEffect, useMemo, useState } from 'react';
import {
  Alert,
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  Divider,
  MenuItem,
  Stack,
  TextField,
  ToggleButton,
  ToggleButtonGroup,
  Typography,
} from '@mui/material';
import { fetchPackages, loginCustomer, registerCustomer, uploadAd } from '../../api.js';

const initialAuth = { email: '', password: '' };
const initialAd = { packageId: '', file: null };

const PublishFlowDialog = ({ zone, open, onClose, onPublished, palette }) => {
  const [mode, setMode] = useState('login'); // login | register
  const [step, setStep] = useState(0); // 0 auth, 1 choose + upload
  const [auth, setAuth] = useState(initialAuth);
  const [ad, setAd] = useState(initialAd);
  const [packages, setPackages] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState('');

  const canContinueAuth = useMemo(() => auth.email && auth.password, [auth.email, auth.password]);
  const canUpload = useMemo(() => auth.email && ad.packageId && ad.file, [auth.email, ad.packageId, ad.file]);

  useEffect(() => {
    if (!open) {
      return;
    }
    setError('');
    setIsLoading(false);
    setStep(0);
    setMode('login');
    setAuth(initialAuth);
    setAd(initialAd);
  }, [open]);

  useEffect(() => {
    if (!open || step !== 1) {
      return;
    }

    let isMounted = true;
    fetchPackages()
      .then((data) => {
        if (isMounted) {
          setPackages(data ?? []);
        }
      })
      .catch((err) => {
        if (isMounted) {
          setError(err.message || 'שגיאה בטעינת החבילות');
        }
      });

    return () => {
      isMounted = false;
    };
  }, [open, step]);

  const handleAuthSubmit = async (event) => {
    event.preventDefault();
    if (!canContinueAuth) return;
    setIsLoading(true);
    setError('');
    try {
      if (mode === 'register') {
        await registerCustomer({ email: auth.email, password: auth.password });
      } else {
        await loginCustomer({ email: auth.email, password: auth.password });
      }
      setStep(1);
    } catch (err) {
      setError(err.message || 'האימות נכשל');
    } finally {
      setIsLoading(false);
    }
  };

  const handleUpload = async (event) => {
    event.preventDefault();
    if (!canUpload) return;
    setIsLoading(true);
    setError('');
    try {
      const response = await uploadAd({
        file: ad.file,
        email: auth.email,
        packageId: Number(ad.packageId),
        zone: Number(zone),
      });
      onPublished?.(response);
      onClose?.();
    } catch (err) {
      setError(err.message || 'העלאת הפרסומת נכשלה');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <Dialog open={open} onClose={onClose} fullWidth maxWidth="sm">
      <DialogTitle
        sx={{
          color: '#fff',
          borderBottom: '1px solid rgba(255,255,255,0.12)',
          background: palette
            ? `linear-gradient(135deg, ${palette.from} 0%, ${palette.to} 55%, rgba(11,18,32,0.95) 100%)`
            : 'linear-gradient(135deg, #6d5efc 0%, #ff3d71 55%, rgba(11,18,32,0.95) 100%)',
        }}
      >
        פרסום באזור {zone}
      </DialogTitle>
      <DialogContent>
        {step === 0 ? (
          <Stack spacing={1.5} sx={{ pt: 1 }}>
            <Typography variant="body2" color="text.secondary">
              כדי לפרסם באזור שאין בו פרסומת, צריך להתחבר. אם אין לך משתמש – בחרי רישום.
            </Typography>

            <ToggleButtonGroup
              exclusive
              value={mode}
              onChange={(_, next) => {
                if (next) {
                  setMode(next);
                  setError('');
                }
              }}
              size="small"
              sx={{ alignSelf: 'flex-start' }}
            >
              <ToggleButton value="login">כניסה</ToggleButton>
              <ToggleButton value="register">רישום</ToggleButton>
            </ToggleButtonGroup>

            <Stack component="form" spacing={1.25} onSubmit={handleAuthSubmit}>
              <TextField
                label="אימייל"
                type="email"
                value={auth.email}
                onChange={(e) => setAuth((c) => ({ ...c, email: e.target.value }))}
                required
              />
              <TextField
                label="סיסמה"
                type="password"
                value={auth.password}
                onChange={(e) => setAuth((c) => ({ ...c, password: e.target.value }))}
                required
              />

              {error ? <Alert severity="error">{error}</Alert> : null}
              <Button type="submit" variant="contained" disabled={!canContinueAuth || isLoading}>
                המשך
              </Button>
            </Stack>
          </Stack>
        ) : (
          <Stack spacing={1.5} sx={{ pt: 1 }}>
            <Typography variant="body2" color="text.secondary">
              בחרי חבילת פרסום והעלי תמונת פרסומת.
            </Typography>
            <Divider />
            <Stack component="form" spacing={1.25} onSubmit={handleUpload}>
              <TextField
                select
                label="חבילה"
                value={ad.packageId}
                onChange={(e) => setAd((c) => ({ ...c, packageId: e.target.value }))}
                required
              >
                {packages.map((pkg) => (
                  <MenuItem key={pkg.id} value={pkg.id}>
                    חבילה {pkg.id} - {pkg.maxEntries} כניסות / {pkg.maxDays} ימים
                  </MenuItem>
                ))}
              </TextField>

              <Button variant="outlined" component="label">
                {ad.file ? ad.file.name : 'בחירת קובץ תמונה'}
                <input
                  hidden
                  type="file"
                  name="file"
                  accept="image/*"
                  onChange={(e) => setAd((c) => ({ ...c, file: e.target.files?.[0] ?? null }))}
                />
              </Button>

              {error ? <Alert severity="error">{error}</Alert> : null}

              <Stack direction="row" spacing={1} justifyContent="space-between">
                <Button onClick={() => setStep(0)} disabled={isLoading}>
                  חזרה
                </Button>
                <Button type="submit" variant="contained" disabled={!canUpload || isLoading}>
                  העלאה
                </Button>
              </Stack>
            </Stack>
          </Stack>
        )}
      </DialogContent>

      <DialogActions>
        <Button onClick={onClose}>סגירה</Button>
      </DialogActions>
    </Dialog>
  );
};

export default PublishFlowDialog;

