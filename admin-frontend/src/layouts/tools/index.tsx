/**
 * Asset Sphere Tools Management
 */

import { useState, useEffect } from "react";

// @mui material components
import Grid from "@mui/material/Grid";
import Card from "@mui/material/Card";
import Icon from "@mui/material/Icon";

// Material Dashboard 2 React components
import MDBox from "components/MDBox";
import MDTypography from "components/MDTypography";
import MDButton from "components/MDButton";

// Material Dashboard 2 React example components
import DashboardLayout from "examples/LayoutContainers/DashboardLayout";
import DashboardNavbar from "examples/Navbars/DashboardNavbar";
import Footer from "examples/Footer";
import DataTable from "examples/Tables/DataTable";

// API
const API_BASE_URL = 'http://localhost:8080';

interface Tool {
  rowId: number;
  toolId: string;
  name: string;
  description: string;
  serialNumber?: string;
  inventoryNumber: string;
  categoryId?: string;
  pricePerDay: number;
  status: 'available' | 'rented' | 'in_service' | 'reserved' | 'lost';
  purchaseDate?: string;
  createdAt: string;
  updatedAt: string;
  visible: boolean;
  category?: {
    name: string;
  };
}

function Tools() {
  const [tools, setTools] = useState<Tool[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchTools();
  }, []);

  const fetchTools = async () => {
    try {
      setLoading(true);
      const response = await fetch(`${API_BASE_URL}/api/customer/tools?size=1000`);
      if (!response.ok) throw new Error('Failed to fetch tools');
      
      const data = await response.json();
      setTools(data.content || []);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to fetch tools');
    } finally {
      setLoading(false);
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'available': return 'success';
      case 'rented': return 'warning';
      case 'in_service': return 'info';
      case 'reserved': return 'secondary';
      case 'lost': return 'error';
      default: return 'dark';
    }
  };

  const getStatusIcon = (status: string) => {
    switch (status) {
      case 'available': return 'check_circle';
      case 'rented': return 'schedule';
      case 'in_service': return 'build';
      case 'reserved': return 'bookmark';
      case 'lost': return 'error';
      default: return 'help';
    }
  };

  const columns = [
    { Header: "Tool ID", accessor: "toolId", align: "left" },
    { Header: "Name", accessor: "name", align: "left" },
    { Header: "Category", accessor: "category", align: "left" },
    { Header: "Inventory #", accessor: "inventoryNumber", align: "center" },
    { Header: "Price/Day", accessor: "price", align: "center" },
    { Header: "Status", accessor: "status", align: "center" },
    { Header: "Actions", accessor: "actions", align: "center" },
  ];

  const rows = tools.map((tool) => ({
    toolId: (
      <MDTypography component="a" href="#" variant="caption" color="text" fontWeight="medium">
        {tool.toolId}
      </MDTypography>
    ),
    name: (
      <MDBox>
        <MDTypography variant="caption" fontWeight="medium" color="text">
          {tool.name}
        </MDTypography>
        <MDTypography variant="caption" color="secondary" display="block">
          {tool.description?.substring(0, 50)}...
        </MDTypography>
      </MDBox>
    ),
    category: (
      <MDTypography variant="caption" color="text" fontWeight="medium">
        {tool.category?.name || 'N/A'}
      </MDTypography>
    ),
    inventoryNumber: (
      <MDTypography variant="caption" color="text" fontWeight="medium">
        {tool.inventoryNumber}
      </MDTypography>
    ),
    price: (
      <MDTypography variant="caption" color="text" fontWeight="medium">
        {tool.pricePerDay} Kč
      </MDTypography>
    ),
    status: (
      <MDBox ml={-1}>
        <MDButton
          variant="text"
          color={getStatusColor(tool.status)}
          size="small"
          iconOnly
        >
          <Icon>{getStatusIcon(tool.status)}</Icon>
        </MDButton>
        <MDTypography variant="caption" color="text" fontWeight="medium" ml={1}>
          {tool.status}
        </MDTypography>
      </MDBox>
    ),
    actions: (
      <MDBox>
        <MDButton
          variant="text"
          color="info"
          size="small"
          onClick={() => handleEdit(tool)}
        >
          <Icon>edit</Icon>
        </MDButton>
        <MDButton
          variant="text"
          color="error"
          size="small"
          onClick={() => handleDelete(tool.toolId)}
        >
          <Icon>delete</Icon>
        </MDButton>
      </MDBox>
    ),
  }));

  const handleEdit = (tool: Tool) => {
    // TODO: Implement edit functionality
    console.log('Edit tool:', tool);
  };

  const handleDelete = (toolId: string) => {
    // TODO: Implement delete functionality
    console.log('Delete tool:', toolId);
  };

  const handleAddNew = () => {
    // TODO: Implement add new tool functionality
    console.log('Add new tool');
  };

  if (loading) {
    return (
      <DashboardLayout>
        <DashboardNavbar />
        <MDBox pt={6} pb={3}>
          <MDBox textAlign="center">
            <MDTypography variant="h6">Loading tools...</MDTypography>
          </MDBox>
        </MDBox>
        <Footer />
      </DashboardLayout>
    );
  }

  if (error) {
    return (
      <DashboardLayout>
        <DashboardNavbar />
        <MDBox pt={6} pb={3}>
          <MDBox textAlign="center">
            <MDTypography variant="h6" color="error">
              Error: {error}
            </MDTypography>
            <MDButton variant="gradient" color="info" onClick={fetchTools} sx={{ mt: 2 }}>
              Retry
            </MDButton>
          </MDBox>
        </MDBox>
        <Footer />
      </DashboardLayout>
    );
  }

  return (
    <DashboardLayout>
      <DashboardNavbar />
      <MDBox pt={6} pb={3}>
        <Grid container spacing={6}>
          <Grid item xs={12}>
            <Card>
              <MDBox
                mx={2}
                mt={-3}
                py={3}
                px={2}
                variant="gradient"
                bgColor="info"
                borderRadius="lg"
                coloredShadow="info"
                display="flex"
                justifyContent="space-between"
                alignItems="center"
              >
                <MDTypography variant="h6" color="white">
                  Tools Management ({tools.length} tools)
                </MDTypography>
                <MDButton
                  variant="contained"
                  color="white"
                  size="small"
                  onClick={handleAddNew}
                >
                  <Icon sx={{ mr: 1 }}>add</Icon>
                  Add New Tool
                </MDButton>
              </MDBox>
              <MDBox pt={3}>
                <DataTable
                  table={{ columns, rows }}
                  isSorted={false}
                  entriesPerPage={false}
                  showTotalEntries={false}
                  noEndBorder
                />
              </MDBox>
            </Card>
          </Grid>
        </Grid>
      </MDBox>
      <Footer />
    </DashboardLayout>
  );
}

export default Tools;