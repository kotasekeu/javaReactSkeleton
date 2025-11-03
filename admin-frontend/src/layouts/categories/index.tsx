/**
 * Asset Sphere Categories Management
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

interface ToolCategory {
  rowId: number;
  categoryId: string;
  name: string;
  parentCategoryId?: string;
  createdAt: string;
  updatedAt: string;
  visible: boolean;
}

function Categories() {
  const [categories, setCategories] = useState<ToolCategory[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchCategories();
  }, []);

  const fetchCategories = async () => {
    try {
      setLoading(true);
      const response = await fetch(`${API_BASE_URL}/api/customer/tools/categories`);
      if (!response.ok) throw new Error('Failed to fetch categories');
      
      const data = await response.json();
      setCategories(data || []);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to fetch categories');
    } finally {
      setLoading(false);
    }
  };

  const columns = [
    { Header: "Category ID", accessor: "categoryId", align: "left" },
    { Header: "Name", accessor: "name", align: "left" },
    { Header: "Parent", accessor: "parent", align: "left" },
    { Header: "Created", accessor: "created", align: "center" },
    { Header: "Actions", accessor: "actions", align: "center" },
  ];

  const rows = categories.map((category) => ({
    categoryId: (
      <MDTypography component="a" href="#" variant="caption" color="text" fontWeight="medium">
        {category.categoryId}
      </MDTypography>
    ),
    name: (
      <MDTypography variant="caption" fontWeight="medium" color="text">
        {category.name}
      </MDTypography>
    ),
    parent: (
      <MDTypography variant="caption" color="text" fontWeight="medium">
        {category.parentCategoryId || 'None'}
      </MDTypography>
    ),
    created: (
      <MDTypography variant="caption" color="text" fontWeight="medium">
        {new Date(category.createdAt).toLocaleDateString()}
      </MDTypography>
    ),
    actions: (
      <MDBox>
        <MDButton variant="text" color="info" size="small">
          <Icon>edit</Icon>
        </MDButton>
        <MDButton variant="text" color="error" size="small">
          <Icon>delete</Icon>
        </MDButton>
      </MDBox>
    ),
  }));

  if (loading) {
    return (
      <DashboardLayout>
        <DashboardNavbar />
        <MDBox pt={6} pb={3}>
          <MDBox textAlign="center">
            <MDTypography variant="h6">Loading categories...</MDTypography>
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
                bgColor="success"
                borderRadius="lg"
                coloredShadow="success"
                display="flex"
                justifyContent="space-between"
                alignItems="center"
              >
                <MDTypography variant="h6" color="white">
                  Categories Management ({categories.length} categories)
                </MDTypography>
                <MDButton variant="contained" color="white" size="small">
                  <Icon sx={{ mr: 1 }}>add</Icon>
                  Add New Category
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

export default Categories;