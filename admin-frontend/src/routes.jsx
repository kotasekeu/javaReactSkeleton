/**
 * Asset Sphere Admin Routes
 * 
 * Routes configuration for the Asset Sphere admin dashboard
 */

// Asset Sphere Admin layouts
import Dashboard from "layouts/dashboard";
import Tools from "layouts/tools";
import Categories from "layouts/categories";
import Customers from "layouts/customers";
import Workers from "layouts/workers";
import Logs from "layouts/logs";

// @mui icons
import Icon from "@mui/material/Icon";

const routes = [
  {
    type: "collapse",
    name: "Dashboard",
    key: "dashboard",
    icon: <Icon fontSize="small">dashboard</Icon>,
    route: "/dashboard",
    component: <Dashboard />,
  },
  {
    type: "title",
    title: "Database Management",
  },
  {
    type: "collapse",
    name: "Tools",
    key: "tools",
    icon: <Icon fontSize="small">build</Icon>,
    route: "/tools",
    component: <Tools />,
  },
  {
    type: "collapse",
    name: "Categories",
    key: "categories",
    icon: <Icon fontSize="small">category</Icon>,
    route: "/categories",
    component: <Categories />,
  },
  {
    type: "collapse",
    name: "Customers",
    key: "customers",
    icon: <Icon fontSize="small">people</Icon>,
    route: "/customers",
    component: <Customers />,
  },
  {
    type: "collapse",
    name: "Workers",
    key: "workers",
    icon: <Icon fontSize="small">badge</Icon>,
    route: "/workers",
    component: <Workers />,
  },
  {
    type: "collapse",
    name: "Activity Logs",
    key: "logs",
    icon: <Icon fontSize="small">history</Icon>,
    route: "/logs",
    component: <Logs />,
  },
];

export default routes;