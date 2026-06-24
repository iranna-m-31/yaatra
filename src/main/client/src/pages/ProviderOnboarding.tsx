import { useEffect, useState } from 'react';
import {
  Alert,
  Box,
  Button,
  LinearProgress,
  Stack,
  Typography
} from '@mui/material';
import { Link, useNavigate } from 'react-router-dom';

const STEPS = ['Business details', 'Service area', 'Photos', 'Review', 'Pending KYC'];

export default function ProviderOnboarding() {
  const navigate = useNavigate();
  const [step, setStep] = useState(0);
  const [profile, setProfile] = useState<any>(null);
  const [message, setMessage] = useState('');
  const [uploading, setUploading] = useState(false);

  useEffect(() => {
    fetch('/api/providers/me', {
      headers: { Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}` }
    })
      .then((r) => r.json())
      .then((data) => {
        setProfile(data);
        if (typeof data.onboardingStep === 'number' && data.onboardingStep > 0) {
          setStep(data.onboardingStep);
        }
        if (data.kycStatus === 'APPROVED' && data.active) {
          navigate('/provider');
        }
      })
      .catch(() => undefined);
  }, [navigate]);

  async function persistStep(nextStep: number) {
    setStep(nextStep);
    try {
      await fetch('/api/providers/me/onboarding', {
        method: 'PATCH',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}`
        },
        body: JSON.stringify({ step: nextStep })
      });
    } catch {
      // non-blocking
    }
  }

  async function uploadPhoto(file: File) {
    setUploading(true);
    const form = new FormData();
    form.append('file', file);
    form.append('mediaType', profile?.category === 'TRANSPORT' ? 'VEHICLE' : 'STAY_ROOM');
    try {
      await fetch('/api/providers/me/media', {
        method: 'POST',
        headers: { Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}` },
        body: form
      });
      setMessage('Photo uploaded');
      const res = await fetch('/api/providers/me', {
        headers: { Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}` }
      });
      setProfile(await res.json());
    } catch (e) {
      setMessage(String(e));
    } finally {
      setUploading(false);
    }
  }

  return (
    <Stack spacing={3} data-testid="provider-onboarding" sx={{ maxWidth: 560, mx: 'auto' }}>
      <Typography variant="h4" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
        Provider onboarding
      </Typography>
      <LinearProgress variant="determinate" value={((step + 1) / STEPS.length) * 100} />
      <Typography variant="body2" color="text.secondary">
        Step {step + 1} of {STEPS.length}: {STEPS[step]}
      </Typography>
      {message && <Alert severity="info">{message}</Alert>}

      {step === 0 && profile && (
        <Box>
          <Typography variant="body1" gutterBottom>
            <strong>{profile.businessName}</strong> · {profile.category === 'STAY' ? 'Stay provider' : 'Vehicle / transport arranger'}
          </Typography>
          <Typography variant="body2" color="text.secondary">
            Registered as {profile.email || 'provider'}. Complete the steps below for admin review.
          </Typography>
        </Box>
      )}
      {step === 1 && profile && (
        <Typography variant="body1">
          Service region: <strong>{profile.region}</strong>
        </Typography>
      )}
      {step === 2 && (
        <Stack spacing={2}>
          <Typography variant="body2">Upload photos of your property or vehicle.</Typography>
          <Button variant="outlined" component="label" disabled={uploading} data-testid="provider-upload-photo">
            {uploading ? 'Uploading…' : 'Choose photo'}
            <input
              type="file"
              accept="image/*"
              hidden
              onChange={(e) => e.target.files?.[0] && uploadPhoto(e.target.files[0])}
            />
          </Button>
          <Stack direction="row" spacing={1} flexWrap="wrap">
            {(profile?.media || []).map((m: any) => (
              <Box
                key={m.id}
                component="img"
                src={m.url}
                alt=""
                sx={{ width: 80, height: 80, objectFit: 'cover', borderRadius: 1 }}
              />
            ))}
          </Stack>
        </Stack>
      )}
      {step === 3 && (
        <Alert severity="info">
          Review complete. Submit for KYC — an admin will approve your listing before you receive requests.
        </Alert>
      )}
      {step === 4 && (
        <Alert severity="warning" data-testid="provider-kyc-pending">
          KYC status: {profile?.kycStatus || 'PENDING'}. You will be notified when approved.
          <Typography variant="body2" sx={{ mt: 1 }}>
            <Link to="/provider">Go to inbox</Link>
          </Typography>
        </Alert>
      )}

      <Stack direction="row" spacing={2}>
        {step > 0 && (
          <Button onClick={() => persistStep(step - 1)} data-testid="onboarding-back">Back</Button>
        )}
        {step < STEPS.length - 1 && (
          <Button variant="contained" onClick={() => persistStep(step + 1)} data-testid="onboarding-next">
            Continue
          </Button>
        )}
      </Stack>
    </Stack>
  );
}
