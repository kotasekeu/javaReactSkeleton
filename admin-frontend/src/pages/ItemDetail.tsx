import React, { useState, useEffect } from 'react';
import {
  Box,
  Container,
  AppBar,
  Toolbar,
  Typography,
  Button,
  Paper,
  Drawer,
  List,
  ListItem,
  ListItemButton,
  ListItemText,
  CircularProgress,
  Alert,
  Grid,
} from '@mui/material';
import LogoutIcon from '@mui/icons-material/Logout';
import EditIcon from '@mui/icons-material/Edit';
import ArrowBackIcon from '@mui/icons-material/ArrowBack';
import { useNavigate, useParams } from 'react-router-dom';

interface ItemData {
  itemId: number;
  name: string;
  categoryId: number;
  categoryName: string;
  description: string;
  price: number;
  stockQuantity: number;
  inStock: boolean;
}

interface ItemDetailProps {
  onLogout: () => void;
}

const ItemDetail: React.FC<ItemDetailProps> = ({ onLogout }) => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [item, setItem] = useState<ItemData | null>(null);

  const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

  useEffect(() => {
    if (id) {
      fetchItem();
    }
  }, [id]);

  const fetchItem = async () => {
    try {
      const response = await fetch(`${API_BASE_URL}/api/items/${id}`);
      if (!response.ok) throw new Error('Failed to fetch item');
      const data = await response.json();
      setItem(data.data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load item');
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = async () => {
    await fetch(`${API_BASE_URL}/api/auth/logout`, { method: 'POST' }).catch(() => {});
    localStorage.removeItem('user');
    localStorage.removeItem('authToken');
    onLogout();
  };

  const user = localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')!) : null;

  const drawerContent = (
    <Box sx={{ width: 250, p: 2 }}>
      <Typography variant="h6" sx={{ mb: 2 }}>
        ERP Menu
      </Typography>
      <List>
        <ListItem disablePadding>
          <ListItemButton onClick={() => navigate('/dashboard')}>
            <ListItemText primary="Dashboard" />
          </ListItemButton>
        </ListItem>
        <ListItem disablePadding>
          <ListItemButton onClick={() => navigate('/items')}>
            <ListItemText primary="Items" />
          </ListItemButton>
        </ListItem>
        <ListItem disablePadding>
          <ListItemButton onClick={() => navigate('/categories')}>
            <ListItemText primary="Categories" />
          </ListItemButton>
        </ListItem>
        <ListItem disablePadding>
          <ListItemButton onClick={() => navigate('/users')}>
            <ListItemText primary="Users" />
          </ListItemButton>
        </ListItem>
      </List>
    </Box>
  );

  const DetailField = ({ label, value }: { label: string; value: string | number | boolean }) => (
    <Box sx={{ mb: 2 }}>
      <Typography variant="subtitle2" sx={{ color: '#666', fontWeight: 600 }}>
        {label}
      </Typography>
      <Typography variant="body1" sx={{ mt: 0.5 }}>
        {typeof value === 'boolean' ? (value ? 'Yes' : 'No') : value}
      </Typography>
    </Box>
  );

  return (
    <Box sx={{ display: 'flex' }}>
      <AppBar position="fixed" sx={{ zIndex: 1300 }}>
        <Toolbar>
          <Typography variant="h6" sx={{ flexGrow: 1 }}>
            Asset Sphere Admin - {user?.username} ({user?.userType})
          </Typography>
          <Button color="inherit" startIcon={<LogoutIcon />} onClick={handleLogout}>
            Logout
          </Button>
        </Toolbar>
      </AppBar>

      <Drawer
        variant="permanent"
        sx={{
          width: 250,
          flexShrink: 0,
          '& .MuiDrawer-paper': {
            width: 250,
            boxSizing: 'border-box',
            mt: 8,
          },
        }}
      >
        {drawerContent}
      </Drawer>

      <Box sx={{ flexGrow: 1, mt: 8, p: 3 }}>
        <Box sx={{ display: 'flex', alignItems: 'center', gap: 2, mb: 3 }}>
          <Button
            startIcon={<ArrowBackIcon />}
            onClick={() => navigate('/items')}
            variant="outlined"
          >
            Back
          </Button>
          <Typography variant="h4">
            Item Details
          </Typography>
        </Box>

        {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

        {loading ? (
          <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
            <CircularProgress />
          </Box>
        ) : item ? (
          <Paper sx={{ p: 4, maxWidth: 800 }}>
            <Grid container spacing={3}>
              <Grid item xs={12} md={6}>
                <DetailField label="Item ID" value={item.itemId} />
                <DetailField label="Name" value={item.name} />
                <DetailField label="Category" value={item.categoryName} />
                <DetailField label="Price" value={`$${item.price.toFixed(2)}`} />
              </Grid>
              <Grid item xs={12} md={6}>
                <DetailField label="Stock Quantity" value={item.stockQuantity} />
                <DetailField label="In Stock" value={item.inStock} />
                <DetailField label="Description" value={item.description} />
              </Grid>
            </Grid>

            <Box sx={{ display: 'flex', gap: 2, mt: 4 }}>
              <Button
                startIcon={<EditIcon />}
                onClick={() => navigate(`/items/${item.itemId}/edit`)}
                variant="contained"
                color="primary"
              >
                Edit Item
              </Button>
              <Button
                variant="outlined"
                onClick={() => navigate('/items')}
              >
                Back to List
              </Button>
            </Box>
          </Paper>
        ) : (
          <Alert severity="error">Item not found</Alert>
        )}
      </Box>
    </Box>
  );
};

export default ItemDetail;
