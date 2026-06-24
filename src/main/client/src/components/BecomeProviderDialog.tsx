import {
  Button,
  Dialog,
  DialogActions,
  DialogContent,
  DialogTitle,
  List,
  ListItem,
  ListItemIcon,
  ListItemText,
  Typography
} from '@mui/material';
import CheckCircleOutlineIcon from '@mui/icons-material/CheckCircleOutline';
import { Link } from 'react-router-dom';

type Props = {
  open: boolean;
  onClose: () => void;
};

export default function BecomeProviderDialog({ open, onClose }: Props) {
  return (
    <Dialog open={open} onClose={onClose} maxWidth="sm" fullWidth data-testid="become-provider-dialog">
      <DialogTitle sx={{ fontFamily: '"Plus Jakarta Sans", sans-serif' }}>
        List your business on Yaatraa
      </DialogTitle>
      <DialogContent>
        <Typography variant="body2" color="text.secondary" paragraph>
          Join our free marketplace and receive booking requests from travellers planning trips in your region.
        </Typography>
        <List dense>
          <ListItem>
            <ListItemIcon sx={{ minWidth: 36 }}>
              <CheckCircleOutlineIcon color="primary" fontSize="small" />
            </ListItemIcon>
            <ListItemText primary="No platform fees — keep 100% of your quoted price" />
          </ListItem>
          <ListItem>
            <ListItemIcon sx={{ minWidth: 36 }}>
              <CheckCircleOutlineIcon color="primary" fontSize="small" />
            </ListItemIcon>
            <ListItemText primary="Stay providers and vehicle / transport arrangers welcome" />
          </ListItem>
          <ListItem>
            <ListItemIcon sx={{ minWidth: 36 }}>
              <CheckCircleOutlineIcon color="primary" fontSize="small" />
            </ListItemIcon>
            <ListItemText primary="Accept, decline, or counter offers from your inbox" />
          </ListItem>
        </List>
      </DialogContent>
      <DialogActions sx={{ px: 3, pb: 2 }}>
        <Button onClick={onClose}>Maybe later</Button>
        <Button
          component={Link}
          to="/register/provider"
          variant="contained"
          onClick={onClose}
          data-testid="become-provider-register"
        >
          Register as provider
        </Button>
      </DialogActions>
    </Dialog>
  );
}
