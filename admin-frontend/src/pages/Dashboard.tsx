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
import { useNavigate } from 'react-router-dom';

interface DashboardProps {
  onLogout: () => void;
}

interface Stats {
  totalItems: number;
  inStockItems: number;
  totalCategories: number;
  totalUsers: number;
}

const Dashboard: React.FC<DashboardProps> = ({ onLogout }) => {
  const [stats, setStats] = useState<Stats>({
    totalItems: 0,
    inStockItems: 0,
    totalCategories: 0,
    totalUsers: 0,
  });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

  useEffect(() => {
    fetchStats();
  }, []);

  const fetchStats = async () => {
    setLoading(true);
    setError('');
    try {
      // Fetch items
      const itemsResponse = await fetch(`${API_BASE_URL}/api/items?page=0&size=1`);
      if (!itemsResponse.ok) throw new Error('Failed to fetch items');
      const itemsData = await itemsResponse.json();
      const totalItems = itemsData.totalElements || 0;

      // Fetch in-stock items count
      const inStockResponse = await fetch(`${API_BASE_URL}/api/items/in-stock?page=0&size=1`);
      const inStockData = inStockResponse.ok ? await inStockResponse.json() : { totalElements: 0 };
      const inStockItems = inStockData.totalElements || 0;

      // Fetch categories
      const categoriesResponse = await fetch(`${API_BASE_URL}/api/categories/list`);
      const categoriesData = categoriesResponse.ok ? await categoriesResponse.json() : { data: [] };
      const totalCategories = categoriesData.data?.length || 0;

      // Fetch users
      const usersResponse = await fetch(`${API_BASE_URL}/api/users?page=0&size=1`);
      const usersData = usersResponse.ok ? await usersResponse.json() : { totalElements: 0 };
      const totalUsers = usersData.totalElements || 0;

      setStats({
        totalItems,
        inStockItems,
        totalCategories,
        totalUsers,
      });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load statistics');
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

  const StatBox = ({ title, value }: { title: string; value: number | string }) => (
    <Paper sx={{ p: 3, textAlign: 'center', backgroundColor: '#f5f5f5' }}>
      <Typography variant="subtitle2" sx={{ color: '#666', mb: 1 }}>
        {title}
      </Typography>
      <Typography variant="h3" sx={{ fontWeight: 'bold', color: '#2196F3' }}>
        {value}
      </Typography>
    </Paper>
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
        <Container maxWidth="lg">
          <Typography variant="h4" sx={{ mb: 4 }}>
            Dashboard
          </Typography>

          {error && <Alert severity="error" sx={{ mb: 2 }}>{error}</Alert>}

          {loading ? (
            <Box sx={{ display: 'flex', justifyContent: 'center', p: 4 }}>
              <CircularProgress />
            </Box>
          ) : (
            <Grid container spacing={3}>
              <Grid item xs={12} sm={6} md={3}>
                <StatBox title="Total Items" value={stats.totalItems} />
              </Grid>
              <Grid item xs={12} sm={6} md={3}>
                <StatBox title="In Stock" value={stats.inStockItems} />
              </Grid>
              <Grid item xs={12} sm={6} md={3}>
                <StatBox title="Categories" value={stats.totalCategories} />
              </Grid>
              <Grid item xs={12} sm={6} md={3}>
                <StatBox title="Users" value={stats.totalUsers} />
              </Grid>
            </Grid>
          )}
        </Container>
      </Box>
    </Box>
  );
};

export default Dashboard;
