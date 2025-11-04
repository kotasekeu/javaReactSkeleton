# Admin Frontend - AssetSphere ERP

The Admin Frontend is a comprehensive React-based ERP (Enterprise Resource Planning) dashboard for managing assets, inventory, users, and categories. Only authenticated admin and editor users can access this interface.

## Features

### Authentication
- **Login System**: Email/username and password-based authentication
- **Session Management**: User information stored in localStorage
- **Automatic Redirects**: Unauthenticated users are redirected to login page
- **Logout**: Clear session and return to login screen

### Dashboard
- **Statistics Overview**: Quick stats showing total items, in-stock items, total categories, and total users
- **Navigation Menu**: Sidebar menu for quick access to all sections
- **User Info**: Displays current logged-in user and their role (ADMIN/EDITOR)

### Items Management
- **List Items**: View all items in paginated table with search and category filtering
- **Create Items**: Add new inventory items with name, description, price, stock quantity, and category
- **Edit Items**: Update item details
- **View Details**: Read-only detail view of individual items
- **Delete Items**: Remove items from inventory (ADMIN users only)
- **Search & Filter**: Find items by name, filter by category
- **Pagination**: Configurable page sizes (5, 10, 25, 50 items per page)

### Categories Management
- **List Categories**: View all categories with search functionality
- **Create Categories**: Add new categories with name and description
- **Edit Categories**: Update category details
- **View Details**: Read-only detail view of categories
- **Delete Categories**: Remove categories (ADMIN users only)
- **Pagination**: Standard pagination for large category lists

### Users Management
- **List Users**: View all system users with search and type filtering
- **Create Users**: Add new admin or editor users with email and password
- **Edit Users**: Update user profile and password
- **View Details**: Read-only user information view
- **Delete Users**: Remove user accounts (ADMIN users only)
- **Filters**: Search by username, filter by user type (ADMIN/EDITOR)

## Role-Based Access Control

### ADMIN Users
- Full access to all features
- Can delete items, categories, and users
- Can create and edit all entity types
- Can manage other users

### EDITOR Users
- Read-only access to dashboards and lists
- Can create new items, categories, and users
- **Cannot delete** any entities
- Delete buttons are hidden from UI

## Technical Stack

- **Framework**: React 19 with TypeScript
- **UI Library**: Material-UI (MUI) v5
- **Styling**: MUI System (sx prop)
- **Routing**: React Router v6
- **Icons**: MUI Icons
- **Build Tool**: Vite
- **Package Manager**: npm
- **State Management**: React hooks (useState, useEffect)
- **HTTP Client**: Fetch API

## Project Structure

```
admin-frontend/
├── src/
│   ├── App.tsx              # Main routing configuration
│   ├── AuthContext.tsx      # Authentication context and hooks
│   ├── pages/
│   │   ├── Login.tsx        # Login page
│   │   ├── Dashboard.tsx    # Dashboard with statistics
│   │   ├── Items.tsx        # Items list view
│   │   ├── ItemDetail.tsx   # Item read-only view
│   │   ├── ItemEdit.tsx     # Item create/edit form
│   │   ├── Categories.tsx   # Categories list view
│   │   ├── CategoryDetail.tsx # Category read-only view
│   │   ├── CategoryEdit.tsx # Category create/edit form
│   │   ├── Users.tsx        # Users list view
│   │   ├── UserDetail.tsx   # User read-only view
│   │   └── UserEdit.tsx     # User create/edit form
│   ├── main.tsx             # Application entry point
│   ├── App.css              # Global styles
│   └── index.css            # Base styles
├── public/                  # Static assets
├── package.json             # Dependencies
├── vite.config.ts          # Vite configuration
└── tsconfig.json           # TypeScript configuration
```

## Getting Started

### Prerequisites
- Node.js 18+ and npm
- Backend API running on localhost:8080 (or configured via VITE_API_BASE_URL)
- Docker Compose (for full stack setup)

### Installation

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

### Environment Configuration

Create a `.env` file in the admin-frontend directory:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Or set via docker-compose environment variable.

## Default Credentials

```
Username: admin
Password: admin123
User Type: ADMIN
```

## Key Components

### Authentication Flow
1. User enters credentials on Login page
2. POST request to `/api/auth/login` with username and password
3. On success, user object stored in localStorage
4. App checks localStorage on mount, redirects if not authenticated
5. All subsequent API requests include user information in headers

### Authorization
- **Client-side**: Delete buttons conditionally rendered based on `user.userType`
- **Server-side**: All DELETE requests require `X-User-Type: ADMIN` header
- **Response**: Returns 403 Forbidden if non-ADMIN user attempts delete

### API Integration
- Base URL: `http://localhost:8080` (or from environment)
- All endpoints follow RESTful patterns
- Responses wrapped in `ApiResponse` object with success/error messages
- Pagination uses `page` and `size` query parameters (0-indexed pages)

### Forms & Validation
- Client-side validation before submission
- Server-side validation provides detailed error messages
- Password requirements: minimum 6 characters
- Email fields validated on input
- Required fields enforced before API calls

## Pages Overview

### Login Page (`/`)
- Pre-filled demo credentials for testing
- Remember-me functionality via localStorage
- Error messages for failed login attempts
- Redirect to dashboard on success

### Dashboard (`/dashboard`)
- Statistics cards showing key metrics
- Sidebar navigation to all management sections
- Protected route - redirects to login if not authenticated

### Items Pages
- `/items` - List all items with search, filter, and pagination
- `/items/new` - Create new item form
- `/items/:id` - View item details (read-only)
- `/items/:id/edit` - Edit item form

### Categories Pages
- `/categories` - List all categories with search and pagination
- `/categories/new` - Create new category form
- `/categories/:id` - View category details (read-only)
- `/categories/:id/edit` - Edit category form

### Users Pages
- `/users` - List all users with search, type filter, and pagination
- `/users/new` - Create new user form
- `/users/:id` - View user details (read-only)
- `/users/:id/edit` - Edit user form

## API Endpoints Used

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout

### Items
- `GET /api/items?page=0&size=10` - List items (paginated)
- `GET /api/items/search?search=term&page=0&size=10` - Search items
- `GET /api/items/by-category/:categoryId?page=0&size=10` - Filter by category
- `GET /api/items/:id` - Get single item
- `POST /api/items` - Create item
- `PUT /api/items/:id` - Update item
- `DELETE /api/items/:id` - Delete item (ADMIN only)

### Categories
- `GET /api/categories?page=0&size=10` - List categories
- `GET /api/categories/search?search=term&page=0&size=10` - Search categories
- `GET /api/categories/:id` - Get single category
- `POST /api/categories` - Create category
- `PUT /api/categories/:id` - Update category
- `DELETE /api/categories/:id` - Delete category (ADMIN only)

### Users
- `GET /api/users?page=0&size=10` - List users
- `GET /api/users/search?search=term&page=0&size=10` - Search users
- `GET /api/users/by-type/:type?page=0&size=10` - Filter by user type
- `GET /api/users/:id` - Get single user
- `POST /api/users` - Create user
- `PUT /api/users/:id` - Update user
- `DELETE /api/users/:id` - Delete user (ADMIN only)

## Development

### Running Tests
```bash
npm run test
```

### Code Quality
- TypeScript for type safety
- ESLint configuration available
- Prettier for code formatting

### Hot Module Reloading
Changes to source files automatically reload in the browser during development.

## Security Notes

- Passwords are BCrypt hashed on the backend
- Session stored in localStorage (suitable for development; use secure cookies for production)
- CORS configured to allow requests from frontend origins
- All delete operations protected by role-based authorization
- X-User-Type header used for authorization enforcement
- Password minimum length: 6 characters

## Troubleshooting

### Login not working
- Verify backend API is running on localhost:8080
- Check browser console for error messages
- Ensure credentials match those in database

### Delete button not appearing
- Verify you're logged in as ADMIN user
- Check user.userType in localStorage browser dev tools

### API connectivity issues
- Check VITE_API_BASE_URL environment variable
- Verify backend is running: `curl http://localhost:8080/swagger-ui/`
- Check browser console for CORS errors

### Form submission fails
- Review error message displayed in UI
- Check browser Network tab to see API response
- Verify all required fields are filled

## Future Enhancements

- User profile management (change password)
- Bulk operations (delete multiple items)
- Export data (CSV, PDF)
- Advanced filtering and sorting
- Real-time notifications
- Audit logs viewer
- Dark mode support
- Two-factor authentication

## License

Part of the AssetSphere project.
