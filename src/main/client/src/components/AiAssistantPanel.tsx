import { useState } from 'react';
import {
  Box,
  Button,
  Drawer,
  IconButton,
  Stack,
  TextField,
  Typography
} from '@mui/material';
import CloseIcon from '@mui/icons-material/Close';
import SmartToyOutlinedIcon from '@mui/icons-material/SmartToyOutlined';

type Props = {
  region: string;
  open: boolean;
  onClose: () => void;
};

export default function AiAssistantPanel({ region, open, onClose }: Props) {
  const [message, setMessage] = useState('');
  const [reply, setReply] = useState('');
  const [loading, setLoading] = useState(false);

  async function send() {
    if (!message.trim()) return;
    setLoading(true);
    try {
      const res = await fetch('/api/ai/chat', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${localStorage.getItem('yaatraa_token') || ''}`
        },
        body: JSON.stringify({ message, region })
      });
      const data = await res.json();
      setReply(data.reply || 'No response');
    } catch {
      setReply('Could not reach AI assistant.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <Drawer anchor="right" open={open} onClose={onClose} data-testid="ai-assistant-panel">
      <Box sx={{ width: 360, p: 2 }}>
        <Stack direction="row" justifyContent="space-between" alignItems="center" sx={{ mb: 2 }}>
          <Stack direction="row" spacing={1} alignItems="center">
            <SmartToyOutlinedIcon color="primary" />
            <Typography variant="h6" sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
              Ask Yaatraa
            </Typography>
          </Stack>
          <IconButton onClick={onClose} aria-label="close">
            <CloseIcon />
          </IconButton>
        </Stack>
        <Typography variant="body2" color="text.secondary" sx={{ mb: 2 }}>
          Questions about {region}? I know local places and trip tips.
        </Typography>
        <TextField
          fullWidth
          multiline
          minRows={2}
          label="Your question"
          value={message}
          onChange={(e) => setMessage(e.target.value)}
          data-testid="ai-chat-input"
        />
        <Button
          variant="contained"
          sx={{ mt: 1.5 }}
          onClick={send}
          disabled={loading}
          data-testid="ai-chat-send"
        >
          {loading ? 'Thinking…' : 'Ask'}
        </Button>
        {reply && (
          <Box sx={{ mt: 2, p: 2, bgcolor: 'action.hover', borderRadius: 2 }} data-testid="ai-chat-reply">
            <Typography variant="body2">{reply}</Typography>
          </Box>
        )}
      </Box>
    </Drawer>
  );
}
