/**
 * Asset Sphere Admin Dashboard
 */

import { useState, useEffect } from "react";

// @mui material components
import Grid from "@mui/material/Grid";

// Material Dashboard 2 React components
import MDBox from "components/MDBox";

// Material Dashboard 2 React example components
import DashboardLayout from "examples/LayoutContainers/DashboardLayout";
import DashboardNavbar from "examples/Navbars/DashboardNavbar";
import Footer from "examples/Footer";
import ComplexStatisticsCard from "examples/Cards/StatisticsCards/ComplexStatisticsCard";

// API
const API_BASE_URL = 'http://localhost:8080';

interface DashboardStats {
  totalTools: number;
  availableTools: number;
  rentedTools: number;
  totalCategories: number;
  totalCustomers: number;
}

function Dashboard() {
  const [stats, setStats] = useState<DashboardStats>({
    totalTools: 0,
    availableTools: 0,
    rentedTools: 0,
    totalCategories: 0,
    totalCustomers: 0,
  });

  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchDashboardStats();
  }, []);

  const fetchDashboardStats = async () => {
    try {
      setLoading(true);
      
      // Fetch tools data
      const toolsResponse = await fetch(`${API_BASE_URL}/api/customer/tools?size=1000`);
      const toolsData = await toolsResponse.json();
      
      // Fetch categories data
      const categoriesResponse = await fetch(`${API_BASE_URL}/api/customer/tools/categories`);
      const categoriesData = await categoriesResponse.json();
      
      // Calculate stats
      const totalTools = toolsData.totalElements || 0;
      const availableTools = toolsData.content.filter((tool: any) => tool.status === 'available').length;
      const rentedTools = toolsData.content.filter((tool: any) => tool.status === 'rented').length;
      const totalCategories = categoriesData.length || 0;
      
      setStats({
        totalTools,
        availableTools,
        rentedTools,
        totalCategories,
        totalCustomers: 5, // Placeholder - would need customer endpoint
      });
    } catch (error) {
      console.error('Failed to fetch dashboard stats:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <DashboardLayout>
      <DashboardNavbar />
      <MDBox py={3}>
        <Grid container spacing={3}>
          <Grid item xs={12} md={6} lg={3}>
            <MDBox mb={1.5}>
              <ComplexStatisticsCard
                color="primary"
                icon="build"
                title="Total Tools"
                count={stats.totalTools}
                percentage={{
                  color: "success",
                  amount: "",
                  label: "in inventory",
                }}
              />
            </MDBox>
          </Grid>
          <Grid item xs={12} md={6} lg={3}>
            <MDBox mb={1.5}>
              <ComplexStatisticsCard
                color="success"
                icon="check_circle"
                title="Available Tools"
                count={stats.availableTools}
                percentage={{
                  color: "success",
                  amount: `${stats.totalTools > 0 ? Math.round((stats.availableTools / stats.totalTools) * 100) : 0}%`,
                  label: "of total inventory",
                }}
              />
            </MDBox>
          </Grid>
          <Grid item xs={12} md={6} lg={3}>
            <MDBox mb={1.5}>
              <ComplexStatisticsCard
                color="warning"
                icon="schedule"
                title="Rented Tools"
                count={stats.rentedTools}
                percentage={{
                  color: "warning",
                  amount: `${stats.totalTools > 0 ? Math.round((stats.rentedTools / stats.totalTools) * 100) : 0}%`,
                  label: "currently rented",
                }}
              />
            </MDBox>
          </Grid>
          <Grid item xs={12} md={6} lg={3}>
            <MDBox mb={1.5}>
              <ComplexStatisticsCard
                color="info"
                icon="category"
                title="Categories"
                count={stats.totalCategories}
                percentage={{
                  color: "info",
                  amount: "",
                  label: "tool categories",
                }}
              />
            </MDBox>
          </Grid>
        </Grid>

        <MDBox mt={4.5}>
          <Grid container spacing={3}>
            <Grid item xs={12} md={6}>
              <MDBox mb={3}>
                <ComplexStatisticsCard
                  color="dark"
                  icon="people"
                  title="Total Customers"
                  count={stats.totalCustomers}
                  percentage={{
                    color: "success",
                    amount: "",
                    label: "registered customers",
                  }}
                />
              </MDBox>
            </Grid>
            <Grid item xs={12} md={6}>
              <MDBox mb={3}>
                <ComplexStatisticsCard
                  color="error"
                  icon="build_circle"
                  title="Tools in Service"
                  count={0}
                  percentage={{
                    color: "error",
                    amount: "0%",
                    label: "need maintenance",
                  }}
                />
              </MDBox>
            </Grid>
          </Grid>
        </MDBox>
      </MDBox>
      <Footer />
    </DashboardLayout>
  );
}

export default Dashboard;